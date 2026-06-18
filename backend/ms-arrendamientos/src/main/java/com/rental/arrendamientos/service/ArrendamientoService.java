package com.rental.arrendamientos.service;

import com.rental.arrendamientos.client.MsAuthClient;
import com.rental.arrendamientos.client.MsClientesClient;
import com.rental.arrendamientos.client.MsConfigClient;
import com.rental.arrendamientos.client.MsInmueblesClient;
import com.rental.arrendamientos.client.dto.ClienteRef;
import com.rental.arrendamientos.client.dto.EstadoBody;
import com.rental.arrendamientos.client.dto.InmuebleRef;
import com.rental.arrendamientos.client.dto.UsuarioRef;
import com.rental.arrendamientos.domain.entity.Arrendamiento;
import com.rental.arrendamientos.domain.entity.CargoAdicionalInmueble;
import com.rental.arrendamientos.domain.entity.ContratoArrendamiento;
import com.rental.arrendamientos.domain.entity.CuotaArrendamiento;
import com.rental.arrendamientos.domain.entity.InspeccionInmueble;
import com.rental.arrendamientos.domain.enums.EstadoArrend;
import com.rental.arrendamientos.domain.enums.EstadoCuota;
import com.rental.arrendamientos.dto.request.ArrendamientoRequest;
import com.rental.arrendamientos.dto.request.CargoRequest;
import com.rental.arrendamientos.dto.request.InspeccionRequest;
import com.rental.arrendamientos.dto.request.PagoCuotaRequest;
import com.rental.arrendamientos.dto.response.ArrendamientoDetalleResponse;
import com.rental.arrendamientos.dto.response.ArrendamientoResponse;
import com.rental.arrendamientos.dto.response.CargoResponse;
import com.rental.arrendamientos.dto.response.ContratoResponse;
import com.rental.arrendamientos.dto.response.CuotaResponse;
import com.rental.arrendamientos.dto.response.InspeccionResponse;
import com.rental.arrendamientos.dto.response.PageResponse;
import com.rental.arrendamientos.exception.BusinessException;
import com.rental.arrendamientos.mapper.ArrendamientoMapper;
import com.rental.arrendamientos.repository.ArrendamientoRepository;
import com.rental.arrendamientos.repository.CargoAdicionalInmuebleRepository;
import com.rental.arrendamientos.repository.ContratoArrendamientoRepository;
import com.rental.arrendamientos.repository.CuotaArrendamientoRepository;
import com.rental.arrendamientos.repository.InspeccionInmuebleRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class ArrendamientoService {

    private static final Logger LOG = Logger.getLogger(ArrendamientoService.class);
    private static final BigDecimal TASA_MORA_DEFAULT = new BigDecimal("0.5"); // % diario
    private static final int DIAS_GRACIA_DEFAULT = 3;

    @Inject
    ArrendamientoRepository arrendamientoRepository;

    @Inject
    ContratoArrendamientoRepository contratoRepository;

    @Inject
    CuotaArrendamientoRepository cuotaRepository;

    @Inject
    CargoAdicionalInmuebleRepository cargoRepository;

    @Inject
    InspeccionInmuebleRepository inspeccionRepository;

    @Inject
    @RestClient
    MsAuthClient msAuthClient;

    @Inject
    @RestClient
    MsClientesClient msClientesClient;

    @Inject
    @RestClient
    MsInmueblesClient msInmueblesClient;

    @Inject
    @RestClient
    MsConfigClient msConfigClient;

    @Transactional
    public PageResponse<ArrendamientoResponse> listar(int page, int size, EstadoArrend estado, UUID clienteId, UUID inmuebleId) {
        var query = arrendamientoRepository.buscar(estado, clienteId, inmuebleId);
        long total = query.count();
        List<ArrendamientoResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(ArrendamientoMapper::toResponse).toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public ArrendamientoDetalleResponse obtenerDetalle(UUID id) {
        return ArrendamientoMapper.toDetalle(obtenerEntidad(id));
    }

    @Transactional
    public ArrendamientoResponse crear(ArrendamientoRequest req) {
        if (!req.getFechaFin().isAfter(req.getFechaInicio())) {
            throw new BusinessException("La fecha de fin debe ser posterior a la de inicio", 400);
        }
        // 1) Cliente válido y no en lista negra
        ClienteRef cliente = obtenerCliente(req.getClienteId());
        if (cliente.isListaNegra()) {
            throw new BusinessException("El cliente está en lista negra y no puede arrendar", 409);
        }
        // 2) Inmueble existe y disponible
        InmuebleRef inmueble = obtenerInmueble(req.getInmuebleId());
        if (!"disponible".equals(inmueble.getEstado())) {
            throw new BusinessException("El inmueble no está disponible", 409);
        }
        if (arrendamientoRepository.tieneArrendamientoVigente(req.getInmuebleId())) {
            throw new BusinessException("El inmueble ya tiene un arrendamiento vigente", 409);
        }
        // 3) Snapshot de canon y depósito
        BigDecimal canon = req.getCanonMensual() != null ? req.getCanonMensual() : inmueble.getPrecioMes();
        if (canon == null || canon.signum() <= 0) {
            throw new BusinessException("El canon mensual debe ser positivo", 400);
        }
        BigDecimal deposito = req.getDepositoPagado() != null ? req.getDepositoPagado()
                : (inmueble.getDepositoGarantia() != null ? inmueble.getDepositoGarantia() : BigDecimal.ZERO);
        int diaCobro = req.getDiaCobro() != null ? req.getDiaCobro() : 1;

        Arrendamiento a = Arrendamiento.builder()
                .clienteId(req.getClienteId()).inmuebleId(req.getInmuebleId()).usuarioId(usuarioActualId())
                .fechaInicio(req.getFechaInicio()).fechaFin(req.getFechaFin())
                .canonMensual(canon).depositoPagado(deposito).diaCobro(diaCobro)
                .incrementoAnual(req.getIncrementoAnual() != null ? req.getIncrementoAnual() : BigDecimal.ZERO)
                .estado(EstadoArrend.activo).observaciones(req.getObservaciones())
                .build();
        arrendamientoRepository.persist(a);

        // 4) Generar cuotas mensuales (una por mes del período, inclusive)
        generarCuotas(a);

        // 5) Marcar el inmueble como arrendado
        cambiarEstadoInmueble(req.getInmuebleId(), "arrendado");
        return ArrendamientoMapper.toResponse(a);
    }

    private void generarCuotas(Arrendamiento a) {
        YearMonth fin = YearMonth.from(a.getFechaFin());
        YearMonth cursor = YearMonth.from(a.getFechaInicio());
        while (!cursor.isAfter(fin)) {
            int dia = Math.min(a.getDiaCobro(), cursor.lengthOfMonth());
            CuotaArrendamiento c = CuotaArrendamiento.builder()
                    .arrendamientoId(a.getId()).mes(cursor.getMonthValue()).anio(cursor.getYear())
                    .fechaVencimiento(cursor.atDay(dia)).monto(a.getCanonMensual())
                    .montoMora(BigDecimal.ZERO).diasMora(0).estado(EstadoCuota.pendiente)
                    .build();
            cuotaRepository.persist(c);
            cursor = cursor.plusMonths(1);
        }
    }

    @Transactional
    public ArrendamientoResponse finalizar(UUID id, String motivo) {
        Arrendamiento a = obtenerEntidad(id);
        if (a.getEstado() == EstadoArrend.finalizado || a.getEstado() == EstadoArrend.cancelado) {
            throw new BusinessException("El arrendamiento ya está cerrado", 409);
        }
        a.setEstado(EstadoArrend.finalizado);
        if (motivo != null && !motivo.isBlank()) {
            a.setMotivoFin(motivo);
        }
        cambiarEstadoInmueble(a.getInmuebleId(), "disponible");
        return ArrendamientoMapper.toResponse(a);
    }

    @Transactional
    public ArrendamientoResponse cancelar(UUID id, String motivo) {
        Arrendamiento a = obtenerEntidad(id);
        if (a.getEstado() == EstadoArrend.finalizado || a.getEstado() == EstadoArrend.cancelado) {
            throw new BusinessException("El arrendamiento ya está cerrado", 409);
        }
        a.setEstado(EstadoArrend.cancelado);
        if (motivo != null && !motivo.isBlank()) {
            a.setMotivoFin(motivo);
        }
        cambiarEstadoInmueble(a.getInmuebleId(), "disponible");
        return ArrendamientoMapper.toResponse(a);
    }

    // ── Cuotas ───────────────────────────────────────────────
    @Transactional
    public List<CuotaResponse> listarCuotas(UUID arrendamientoId) {
        obtenerEntidad(arrendamientoId);
        List<CuotaArrendamiento> cuotas = cuotaRepository.listByArrendamiento(arrendamientoId);
        cuotas.forEach(this::aplicarMora);
        return cuotas.stream().map(ArrendamientoMapper::toCuotaResponse).toList();
    }

    @Transactional
    public CuotaResponse pagarCuota(UUID cuotaId, PagoCuotaRequest req) {
        CuotaArrendamiento c = cuotaRepository.findByIdOptional(cuotaId)
                .orElseThrow(() -> new BusinessException("Cuota no encontrada: " + cuotaId, 404));
        if (c.getEstado() == EstadoCuota.pagada || c.getEstado() == EstadoCuota.condonada) {
            throw new BusinessException("La cuota ya está pagada o condonada", 409);
        }
        aplicarMora(c);
        c.setEstado(EstadoCuota.pagada);
        LocalDate fechaPago = req != null && req.getFechaPago() != null ? req.getFechaPago() : LocalDate.now();
        c.setPagadaAt(fechaPago.atStartOfDay().atOffset(OffsetDateTime.now().getOffset()));
        return ArrendamientoMapper.toCuotaResponse(c);
    }

    /** Mora lazy: si la cuota pendiente venció más allá de los días de gracia, calcula días/monto de mora. */
    private void aplicarMora(CuotaArrendamiento c) {
        if (c.getEstado() == EstadoCuota.pagada || c.getEstado() == EstadoCuota.condonada) {
            return;
        }
        long diasVencida = ChronoUnit.DAYS.between(c.getFechaVencimiento(), LocalDate.now());
        int gracia = diasGraciaMora();
        if (diasVencida > gracia) {
            int diasMora = (int) (diasVencida - gracia);
            BigDecimal mora = c.getMonto()
                    .multiply(tasaMoraDiaria().divide(new BigDecimal("100")))
                    .multiply(BigDecimal.valueOf(diasMora))
                    .setScale(2, RoundingMode.HALF_UP);
            c.setDiasMora(diasMora);
            c.setMontoMora(mora);
            c.setEstado(EstadoCuota.en_mora);
        }
    }

    // ── Cargos ───────────────────────────────────────────────
    @Transactional
    public List<CargoResponse> listarCargos(UUID arrendamientoId) {
        obtenerEntidad(arrendamientoId);
        return cargoRepository.listByArrendamiento(arrendamientoId).stream()
                .map(ArrendamientoMapper::toCargoResponse).toList();
    }

    @Transactional
    public CargoResponse agregarCargo(UUID arrendamientoId, CargoRequest req) {
        Arrendamiento a = obtenerEntidad(arrendamientoId);
        if (a.getEstado() == EstadoArrend.cancelado) {
            throw new BusinessException("No se pueden agregar cargos a un arrendamiento cancelado", 409);
        }
        CargoAdicionalInmueble c = CargoAdicionalInmueble.builder()
                .arrendamientoId(arrendamientoId).concepto(req.getConcepto()).monto(req.getMonto())
                .motivo(req.getMotivo()).registradoPor(usuarioActualId())
                .build();
        cargoRepository.persist(c);
        return ArrendamientoMapper.toCargoResponse(c);
    }

    // ── Contrato ─────────────────────────────────────────────
    @Transactional
    public ContratoResponse generarContrato(UUID arrendamientoId) {
        obtenerEntidad(arrendamientoId);
        if (contratoRepository.findByArrendamiento(arrendamientoId).isPresent()) {
            throw new BusinessException("El arrendamiento ya tiene un contrato", 409);
        }
        String prefijo = prefijoContrato();
        String nro = prefijo + "-" + String.format("%05d", contratoRepository.count() + 1);
        ContratoArrendamiento contrato = ContratoArrendamiento.builder()
                .arrendamientoId(arrendamientoId).nroContrato(nro).firmadoCliente(false).firmadoAgente(false)
                .build();
        contratoRepository.persist(contrato);
        return ArrendamientoMapper.toContratoResponse(contrato);
    }

    @Transactional
    public ContratoResponse obtenerContrato(UUID arrendamientoId) {
        return contratoRepository.findByArrendamiento(arrendamientoId)
                .map(ArrendamientoMapper::toContratoResponse)
                .orElseThrow(() -> new BusinessException("El arrendamiento no tiene contrato", 404));
    }

    // ── Inspecciones ─────────────────────────────────────────
    @Transactional
    public List<InspeccionResponse> listarInspecciones(UUID arrendamientoId) {
        obtenerEntidad(arrendamientoId);
        return inspeccionRepository.listByArrendamiento(arrendamientoId).stream()
                .map(ArrendamientoMapper::toInspeccionResponse).toList();
    }

    @Transactional
    public InspeccionResponse registrarInspeccion(UUID arrendamientoId, InspeccionRequest req) {
        obtenerEntidad(arrendamientoId);
        InspeccionInmueble i = InspeccionInmueble.builder()
                .arrendamientoId(arrendamientoId).tipo(req.getTipo()).fecha(req.getFecha())
                .descripcion(req.getDescripcion()).condicionGeneral(req.getCondicionGeneral())
                .fotosUrl(req.getFotosUrl()).observaciones(req.getObservaciones())
                .realizadoPor(usuarioActualId())
                .build();
        inspeccionRepository.persist(i);
        return ArrendamientoMapper.toInspeccionResponse(i);
    }

    // ── Helpers ──────────────────────────────────────────────
    private Arrendamiento obtenerEntidad(UUID id) {
        return arrendamientoRepository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Arrendamiento no encontrado: " + id, 404));
    }

    private ClienteRef obtenerCliente(UUID id) {
        try {
            return msClientesClient.obtener(id);
        } catch (Exception e) {
            throw new BusinessException("Cliente no encontrado: " + id, 404);
        }
    }

    private InmuebleRef obtenerInmueble(UUID id) {
        try {
            return msInmueblesClient.obtener(id);
        } catch (Exception e) {
            throw new BusinessException("Inmueble no encontrado: " + id, 404);
        }
    }

    private void cambiarEstadoInmueble(UUID inmuebleId, String estado) {
        try {
            msInmueblesClient.cambiarEstado(inmuebleId, new EstadoBody(estado));
        } catch (Exception e) {
            LOG.warnf("No se pudo cambiar el estado del inmueble %s a %s: %s", inmuebleId, estado, e.getMessage());
        }
    }

    private String prefijoContrato() {
        try {
            return msConfigClient.obtener("prefijo_contrato_i").getValor();
        } catch (Exception e) {
            return "ARR";
        }
    }

    private BigDecimal tasaMoraDiaria() {
        try {
            return new BigDecimal(msConfigClient.obtener("tasa_mora_diaria").getValor());
        } catch (Exception e) {
            return TASA_MORA_DEFAULT;
        }
    }

    private int diasGraciaMora() {
        try {
            return Integer.parseInt(msConfigClient.obtener("dias_gracia_mora").getValor());
        } catch (Exception e) {
            return DIAS_GRACIA_DEFAULT;
        }
    }

    private UUID usuarioActualId() {
        try {
            UsuarioRef ref = msAuthClient.me();
            return ref != null ? ref.getId() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
