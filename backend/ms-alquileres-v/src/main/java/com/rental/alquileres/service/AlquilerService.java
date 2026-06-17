package com.rental.alquileres.service;

import com.rental.alquileres.client.MsAuthClient;
import com.rental.alquileres.client.MsClientesClient;
import com.rental.alquileres.client.MsConfigClient;
import com.rental.alquileres.client.MsVehiculosClient;
import com.rental.alquileres.client.dto.CategoriaRef;
import com.rental.alquileres.client.dto.ClienteRef;
import com.rental.alquileres.client.dto.EstadoBody;
import com.rental.alquileres.client.dto.KilometrajeBody;
import com.rental.alquileres.client.dto.UsuarioRef;
import com.rental.alquileres.client.dto.VehiculoRef;
import com.rental.alquileres.domain.entity.AlquilerVehiculo;
import com.rental.alquileres.domain.entity.CargoAdicionalVehiculo;
import com.rental.alquileres.domain.entity.ContratoVehiculo;
import com.rental.alquileres.domain.enums.EstadoAlquilerV;
import com.rental.alquileres.dto.request.CargoRequest;
import com.rental.alquileres.dto.request.DevolucionRequest;
import com.rental.alquileres.dto.request.EntregaRequest;
import com.rental.alquileres.dto.request.ReservaRequest;
import com.rental.alquileres.dto.response.AlquilerDetalleResponse;
import com.rental.alquileres.dto.response.AlquilerResponse;
import com.rental.alquileres.dto.response.CargoResponse;
import com.rental.alquileres.dto.response.ContratoResponse;
import com.rental.alquileres.dto.response.PageResponse;
import com.rental.alquileres.exception.BusinessException;
import com.rental.alquileres.mapper.AlquilerMapper;
import com.rental.alquileres.repository.AlquilerVehiculoRepository;
import com.rental.alquileres.repository.CargoAdicionalVehiculoRepository;
import com.rental.alquileres.repository.ContratoVehiculoRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class AlquilerService {

    private static final Logger LOG = Logger.getLogger(AlquilerService.class);
    /** Tarifa fija por unidad de combustible faltante (no hay parámetro dedicado en config). */
    private static final BigDecimal COSTO_COMBUSTIBLE_UNIDAD = new BigDecimal("50");

    @Inject
    AlquilerVehiculoRepository alquilerRepository;

    @Inject
    ContratoVehiculoRepository contratoRepository;

    @Inject
    CargoAdicionalVehiculoRepository cargoRepository;

    @Inject
    @RestClient
    MsAuthClient msAuthClient;

    @Inject
    @RestClient
    MsClientesClient msClientesClient;

    @Inject
    @RestClient
    MsVehiculosClient msVehiculosClient;

    @Inject
    @RestClient
    MsConfigClient msConfigClient;

    @Transactional
    public PageResponse<AlquilerResponse> listar(int page, int size, EstadoAlquilerV estado, UUID clienteId, UUID vehiculoId) {
        var query = alquilerRepository.buscar(estado, clienteId, vehiculoId);
        long total = query.count();
        List<AlquilerResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(AlquilerMapper::toResponse).toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public AlquilerDetalleResponse obtenerDetalle(UUID id) {
        return AlquilerMapper.toDetalle(obtenerEntidad(id));
    }

    @Transactional
    public AlquilerResponse crear(ReservaRequest req) {
        if (req.getFechaFinPrevista().isBefore(req.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la de inicio", 400);
        }
        // 1) Cliente válido y no en lista negra
        ClienteRef cliente = obtenerCliente(req.getClienteId());
        if (cliente.isListaNegra()) {
            throw new BusinessException("El cliente está en lista negra y no puede alquilar", 409);
        }
        // 2) Vehículo existe y disponible
        VehiculoRef vehiculo = obtenerVehiculo(req.getVehiculoId());
        if (!"disponible".equals(vehiculo.getEstado())) {
            throw new BusinessException("El vehículo no está disponible", 409);
        }
        // 3) Sin solape de fechas
        if (alquilerRepository.haySolape(req.getVehiculoId(), req.getFechaInicio(), req.getFechaFinPrevista())) {
            throw new BusinessException("El vehículo ya tiene un alquiler en esas fechas", 409);
        }
        // 4) Snapshot de tarifa desde la categoría
        CategoriaRef categoria = categoriaDe(vehiculo.getCategoriaId());
        long dias = dias(req.getFechaInicio(), req.getFechaFinPrevista());
        BigDecimal totalEstimado = categoria.getPrecioDia().multiply(BigDecimal.valueOf(dias));
        BigDecimal deposito = req.getDepositoCobrado() != null ? req.getDepositoCobrado() : categoria.getDeposito();

        AlquilerVehiculo a = AlquilerVehiculo.builder()
                .clienteId(req.getClienteId()).vehiculoId(req.getVehiculoId()).usuarioId(usuarioActualId())
                .fechaInicio(req.getFechaInicio()).fechaFinPrevista(req.getFechaFinPrevista())
                .precioDia(categoria.getPrecioDia()).depositoCobrado(deposito).totalEstimado(totalEstimado)
                .kmSalida(0).estado(EstadoAlquilerV.reservado)
                .lugarEntrega(req.getLugarEntrega()).observaciones(req.getObservaciones())
                .build();
        alquilerRepository.persist(a);

        // 5) Reservar el vehículo (en_alquiler) en ms-vehiculos
        cambiarEstadoVehiculo(req.getVehiculoId(), "en_alquiler");
        return AlquilerMapper.toResponse(a);
    }

    @Transactional
    public AlquilerResponse entregar(UUID id, EntregaRequest req) {
        AlquilerVehiculo a = obtenerEntidad(id);
        if (a.getEstado() != EstadoAlquilerV.reservado) {
            throw new BusinessException("Solo se puede entregar un alquiler reservado", 409);
        }
        a.setKmSalida(req.getKmSalida());
        a.setCombustibleSalida(req.getCombustibleSalida());
        if (req.getLugarEntrega() != null) {
            a.setLugarEntrega(req.getLugarEntrega());
        }
        a.setEstado(EstadoAlquilerV.activo);
        return AlquilerMapper.toResponse(a);
    }

    @Transactional
    public AlquilerDetalleResponse completar(UUID id, DevolucionRequest req) {
        AlquilerVehiculo a = obtenerEntidad(id);
        if (a.getEstado() != EstadoAlquilerV.activo) {
            throw new BusinessException("Solo se puede completar un alquiler activo", 409);
        }
        if (req.getKmRetorno() < a.getKmSalida()) {
            throw new BusinessException("El km de retorno no puede ser menor al de salida", 400);
        }
        a.setFechaFinReal(req.getFechaFinReal());
        a.setKmRetorno(req.getKmRetorno());
        a.setCombustibleRetorno(req.getCombustibleRetorno());
        if (req.getLugarDevolucion() != null) {
            a.setLugarDevolucion(req.getLugarDevolucion());
        }
        a.setEstado(EstadoAlquilerV.completado);

        // Cargos automáticos: km excedente + combustible faltante
        VehiculoRef vehiculo = obtenerVehiculo(a.getVehiculoId());
        CategoriaRef categoria = categoriaDe(vehiculo.getCategoriaId());
        long dias = dias(a.getFechaInicio(), req.getFechaFinReal());
        int kmRecorrido = req.getKmRetorno() - a.getKmSalida();
        long kmLibre = (long) categoria.getKmLibreDia() * dias;
        if (kmRecorrido > kmLibre) {
            BigDecimal monto = categoria.getCostoKmExtra().multiply(BigDecimal.valueOf(kmRecorrido - kmLibre));
            crearCargo(a.getId(), "Km excedente", monto, (kmRecorrido - kmLibre) + " km sobre el límite");
        }
        if (a.getCombustibleSalida() != null && a.getCombustibleRetorno() != null
                && a.getCombustibleRetorno().compareTo(a.getCombustibleSalida()) < 0) {
            BigDecimal diff = a.getCombustibleSalida().subtract(a.getCombustibleRetorno());
            crearCargo(a.getId(), "Combustible faltante", diff.multiply(COSTO_COMBUSTIBLE_UNIDAD), "Diferencia de combustible");
        }

        a.setTotalFinal(recalcularTotalFinal(a));

        // Liberar el vehículo y sincronizar kilometraje
        cambiarEstadoVehiculo(a.getVehiculoId(), "disponible");
        actualizarKilometraje(a.getVehiculoId(), req.getKmRetorno());
        return AlquilerMapper.toDetalle(a);
    }

    @Transactional
    public AlquilerResponse cancelar(UUID id, String motivo) {
        AlquilerVehiculo a = obtenerEntidad(id);
        if (a.getEstado() == EstadoAlquilerV.completado || a.getEstado() == EstadoAlquilerV.cancelado) {
            throw new BusinessException("El alquiler no se puede cancelar en su estado actual", 409);
        }
        a.setEstado(EstadoAlquilerV.cancelado);
        if (motivo != null && !motivo.isBlank()) {
            a.setObservaciones((a.getObservaciones() != null ? a.getObservaciones() + " | " : "") + "Cancelado: " + motivo);
        }
        cambiarEstadoVehiculo(a.getVehiculoId(), "disponible");
        return AlquilerMapper.toResponse(a);
    }

    @Transactional
    public List<CargoResponse> listarCargos(UUID alquilerId) {
        obtenerEntidad(alquilerId);
        return cargoRepository.listByAlquiler(alquilerId).stream().map(AlquilerMapper::toCargoResponse).toList();
    }

    @Transactional
    public CargoResponse agregarCargo(UUID alquilerId, CargoRequest req) {
        AlquilerVehiculo a = obtenerEntidad(alquilerId);
        if (a.getEstado() == EstadoAlquilerV.cancelado) {
            throw new BusinessException("No se pueden agregar cargos a un alquiler cancelado", 409);
        }
        CargoAdicionalVehiculo c = crearCargo(alquilerId, req.getConcepto(), req.getMonto(), req.getMotivo());
        return AlquilerMapper.toCargoResponse(c);
    }

    @Transactional
    public ContratoResponse generarContrato(UUID alquilerId) {
        obtenerEntidad(alquilerId);
        if (contratoRepository.findByAlquiler(alquilerId).isPresent()) {
            throw new BusinessException("El alquiler ya tiene un contrato", 409);
        }
        String prefijo = prefijoContrato();
        String nro = prefijo + "-" + String.format("%05d", contratoRepository.count() + 1);
        ContratoVehiculo contrato = ContratoVehiculo.builder()
                .alquilerId(alquilerId).nroContrato(nro).firmadoCliente(false).firmadoAgente(false)
                .build();
        contratoRepository.persist(contrato);
        return AlquilerMapper.toContratoResponse(contrato);
    }

    @Transactional
    public ContratoResponse obtenerContrato(UUID alquilerId) {
        return contratoRepository.findByAlquiler(alquilerId)
                .map(AlquilerMapper::toContratoResponse)
                .orElseThrow(() -> new BusinessException("El alquiler no tiene contrato", 404));
    }

    // ── Helpers ──────────────────────────────────────────────

    private CargoAdicionalVehiculo crearCargo(UUID alquilerId, String concepto, BigDecimal monto, String motivo) {
        CargoAdicionalVehiculo c = CargoAdicionalVehiculo.builder()
                .alquilerId(alquilerId).concepto(concepto).monto(monto).motivo(motivo)
                .registradoPor(usuarioActualId())
                .build();
        cargoRepository.persist(c);
        return c;
    }

    private BigDecimal recalcularTotalFinal(AlquilerVehiculo a) {
        BigDecimal cargos = cargoRepository.listByAlquiler(a.getId()).stream()
                .map(CargoAdicionalVehiculo::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal base = a.getTotalEstimado() != null ? a.getTotalEstimado() : BigDecimal.ZERO;
        return base.add(cargos);
    }

    private long dias(java.time.LocalDate inicio, java.time.LocalDate fin) {
        return Math.max(1, ChronoUnit.DAYS.between(inicio, fin));
    }

    private AlquilerVehiculo obtenerEntidad(UUID id) {
        return alquilerRepository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Alquiler no encontrado: " + id, 404));
    }

    private ClienteRef obtenerCliente(UUID id) {
        try {
            return msClientesClient.obtener(id);
        } catch (Exception e) {
            throw new BusinessException("Cliente no encontrado: " + id, 404);
        }
    }

    private VehiculoRef obtenerVehiculo(UUID id) {
        try {
            return msVehiculosClient.obtener(id);
        } catch (Exception e) {
            throw new BusinessException("Vehículo no encontrado: " + id, 404);
        }
    }

    private CategoriaRef categoriaDe(UUID categoriaId) {
        return msVehiculosClient.listarCategorias().stream()
                .filter(c -> c.getId().equals(categoriaId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Categoría del vehículo no encontrada", 404));
    }

    private void cambiarEstadoVehiculo(UUID vehiculoId, String estado) {
        try {
            msVehiculosClient.cambiarEstado(vehiculoId, new EstadoBody(estado));
        } catch (Exception e) {
            LOG.warnf("No se pudo cambiar el estado del vehículo %s a %s: %s", vehiculoId, estado, e.getMessage());
        }
    }

    private void actualizarKilometraje(UUID vehiculoId, int km) {
        try {
            msVehiculosClient.cambiarKilometraje(vehiculoId, new KilometrajeBody(km));
        } catch (Exception e) {
            LOG.warnf("No se pudo actualizar el kilometraje del vehículo %s: %s", vehiculoId, e.getMessage());
        }
    }

    private String prefijoContrato() {
        try {
            return msConfigClient.obtener("prefijo_contrato_v").getValor();
        } catch (Exception e) {
            return "ALQ";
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
