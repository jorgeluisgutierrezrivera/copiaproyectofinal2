package com.rental.pagos.service;

import com.rental.pagos.client.MsArrendamientosClient;
import com.rental.pagos.client.MsAuthClient;
import com.rental.pagos.client.MsClientesClient;
import com.rental.pagos.client.MsConfigClient;
import com.rental.pagos.client.dto.ClienteRef;
import com.rental.pagos.client.dto.UsuarioRef;
import com.rental.pagos.domain.entity.Pago;
import com.rental.pagos.domain.entity.Recibo;
import com.rental.pagos.domain.enums.EstadoPago;
import com.rental.pagos.domain.enums.TipoOrigenPago;
import com.rental.pagos.domain.enums.TipoPago;
import com.rental.pagos.dto.request.PagoRequest;
import com.rental.pagos.dto.response.PageResponse;
import com.rental.pagos.dto.response.PagoDetalleResponse;
import com.rental.pagos.dto.response.PagoResponse;
import com.rental.pagos.dto.response.ReciboResponse;
import com.rental.pagos.exception.BusinessException;
import com.rental.pagos.mapper.PagoMapper;
import com.rental.pagos.repository.PagoRepository;
import com.rental.pagos.repository.ReciboRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class PagoService {

    private static final Logger LOG = Logger.getLogger(PagoService.class);

    @Inject
    PagoRepository pagoRepository;

    @Inject
    ReciboRepository reciboRepository;

    @Inject
    @RestClient
    MsAuthClient msAuthClient;

    @Inject
    @RestClient
    MsClientesClient msClientesClient;

    @Inject
    @RestClient
    MsConfigClient msConfigClient;

    @Inject
    @RestClient
    MsArrendamientosClient msArrendamientosClient;

    @Transactional
    public PageResponse<PagoResponse> listar(int page, int size, EstadoPago estado, UUID clienteId,
            TipoOrigenPago tipoOrigen, UUID referenciaId) {
        var query = pagoRepository.buscar(estado, clienteId, tipoOrigen, referenciaId);
        long total = query.count();
        List<PagoResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(PagoMapper::toResponse).toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public PagoDetalleResponse obtenerDetalle(UUID id) {
        return PagoMapper.toDetalle(obtenerEntidad(id));
    }

    @Transactional
    public PagoResponse registrar(PagoRequest req) {
        // 1) Cliente válido
        obtenerCliente(req.getClienteId());

        // 2) Registrar el pago (procesado, en caja)
        Pago p = Pago.builder()
                .clienteId(req.getClienteId()).tipoOrigen(req.getTipoOrigen()).referenciaId(req.getReferenciaId())
                .tipoPago(req.getTipoPago()).metodoPago(req.getMetodoPago()).monto(req.getMonto())
                .estado(EstadoPago.procesado).referenciaExterna(req.getReferenciaExterna()).notas(req.getNotas())
                .registradoPor(usuarioActualId()).pagadoAt(OffsetDateTime.now())
                .build();
        pagoRepository.persist(p);

        // 3) Si salda una cuota de arrendamiento, marcarla pagada en M07 (best-effort)
        if (req.getTipoOrigen() == TipoOrigenPago.arrendamiento_inmueble && req.getTipoPago() == TipoPago.cuota) {
            marcarCuotaPagada(req.getReferenciaId());
        }
        return PagoMapper.toResponse(p);
    }

    @Transactional
    public PagoResponse anular(UUID id, String motivo) {
        Pago p = obtenerEntidad(id);
        if (p.getEstado() != EstadoPago.procesado) {
            throw new BusinessException("Solo se puede anular un pago procesado", 409);
        }
        if (reciboRepository.findByPago(id).isPresent()) {
            throw new BusinessException("El pago tiene un recibo emitido; no se puede anular", 409);
        }
        p.setEstado(EstadoPago.reembolsado);
        if (motivo != null && !motivo.isBlank()) {
            p.setNotas((p.getNotas() != null ? p.getNotas() + " | " : "") + "Anulado: " + motivo);
        }
        return PagoMapper.toResponse(p);
    }

    @Transactional
    public ReciboResponse emitirRecibo(UUID pagoId) {
        Pago p = obtenerEntidad(pagoId);
        if (p.getEstado() != EstadoPago.procesado) {
            throw new BusinessException("Solo se emite recibo de un pago procesado", 409);
        }
        if (reciboRepository.findByPago(pagoId).isPresent()) {
            throw new BusinessException("El pago ya tiene un recibo", 409);
        }
        String nro = prefijoRecibo() + "-" + String.format("%05d", reciboRepository.count() + 1);
        Recibo r = Recibo.builder().pagoId(pagoId).nroRecibo(nro).emitidoPor(usuarioActualId()).build();
        reciboRepository.persist(r);
        return PagoMapper.toReciboResponse(r);
    }

    @Transactional
    public ReciboResponse obtenerRecibo(UUID pagoId) {
        return reciboRepository.findByPago(pagoId)
                .map(PagoMapper::toReciboResponse)
                .orElseThrow(() -> new BusinessException("El pago no tiene recibo", 404));
    }

    // ── Helpers ──────────────────────────────────────────────
    private Pago obtenerEntidad(UUID id) {
        return pagoRepository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Pago no encontrado: " + id, 404));
    }

    private ClienteRef obtenerCliente(UUID id) {
        try {
            return msClientesClient.obtener(id);
        } catch (Exception e) {
            throw new BusinessException("Cliente no encontrado: " + id, 404);
        }
    }

    private void marcarCuotaPagada(UUID cuotaId) {
        try {
            msArrendamientosClient.pagarCuota(cuotaId);
        } catch (Exception e) {
            LOG.warnf("No se pudo marcar la cuota %s como pagada en ms-arrendamientos: %s", cuotaId, e.getMessage());
        }
    }

    private String prefijoRecibo() {
        try {
            return msConfigClient.obtener("prefijo_recibo").getValor();
        } catch (Exception e) {
            return "REC";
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
