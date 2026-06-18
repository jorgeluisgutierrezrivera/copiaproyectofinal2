package com.rental.notificaciones.service;

import com.rental.notificaciones.client.MsArrendamientosClient;
import com.rental.notificaciones.client.MsClientesClient;
import com.rental.notificaciones.client.MsConfigClient;
import com.rental.notificaciones.client.dto.ClienteRef;
import com.rental.notificaciones.client.dto.CuotaRef;
import com.rental.notificaciones.domain.entity.Notificacion;
import com.rental.notificaciones.domain.enums.CanalNotif;
import com.rental.notificaciones.domain.enums.EstadoNotif;
import com.rental.notificaciones.dto.request.NotificacionRequest;
import com.rental.notificaciones.dto.request.RecordatorioRequest;
import com.rental.notificaciones.dto.response.NotificacionResponse;
import com.rental.notificaciones.dto.response.PageResponse;
import com.rental.notificaciones.exception.BusinessException;
import com.rental.notificaciones.mapper.NotificacionMapper;
import com.rental.notificaciones.repository.NotificacionRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class NotificacionService {

    private static final Logger LOG = Logger.getLogger(NotificacionService.class);

    @Inject
    NotificacionRepository repository;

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
    public PageResponse<NotificacionResponse> listar(int page, int size, EstadoNotif estado, UUID clienteId, CanalNotif canal) {
        var query = repository.buscar(estado, clienteId, canal);
        long total = query.count();
        List<NotificacionResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(NotificacionMapper::toResponse).toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public NotificacionResponse obtener(UUID id) {
        return NotificacionMapper.toResponse(obtenerEntidad(id));
    }

    @Transactional
    public NotificacionResponse registrar(NotificacionRequest req) {
        obtenerCliente(req.getClienteId());
        Notificacion n = Notificacion.builder()
                .clienteId(req.getClienteId()).canal(req.getCanal()).asunto(req.getAsunto())
                .mensaje(req.getMensaje()).tipoOrigen(req.getTipoOrigen()).referenciaId(req.getReferenciaId())
                .estado(EstadoNotif.pendiente).intentos(0)
                .build();
        repository.persist(n);
        return NotificacionMapper.toResponse(n);
    }

    @Transactional
    public NotificacionResponse enviar(UUID id) {
        Notificacion n = obtenerEntidad(id);
        if (n.getEstado() == EstadoNotif.enviado) {
            throw new BusinessException("La notificación ya fue enviada", 409);
        }
        procesarEnvio(n);
        return NotificacionMapper.toResponse(n);
    }

    @Transactional
    public NotificacionResponse reintentar(UUID id) {
        Notificacion n = obtenerEntidad(id);
        if (n.getEstado() == EstadoNotif.enviado) {
            throw new BusinessException("La notificación ya fue enviada; no requiere reintento", 409);
        }
        procesarEnvio(n);
        return NotificacionMapper.toResponse(n);
    }

    @Transactional
    public List<NotificacionResponse> recordatoriosCuotas(RecordatorioRequest req) {
        obtenerCliente(req.getClienteId());
        List<CuotaRef> cuotas = listarCuotas(req.getArrendamientoId());
        CanalNotif canal = req.getCanal() != null ? req.getCanal() : CanalNotif.email;
        String empresa = nombreEmpresa();
        List<NotificacionResponse> creadas = new ArrayList<>();
        for (CuotaRef c : cuotas) {
            if (!"pendiente".equals(c.getEstado()) && !"en_mora".equals(c.getEstado())) {
                continue;
            }
            Notificacion n = Notificacion.builder()
                    .clienteId(req.getClienteId()).canal(canal)
                    .tipoOrigen("arrendamiento_inmueble").referenciaId(c.getId())
                    .asunto("Recordatorio de cuota " + c.getMes() + "/" + c.getAnio())
                    .mensaje(empresa + ": su cuota " + c.getMes() + "/" + c.getAnio() + " por "
                            + c.getMonto() + " está " + c.getEstado() + ". Por favor regularícela.")
                    .estado(EstadoNotif.pendiente).intentos(0)
                    .build();
            repository.persist(n);
            creadas.add(NotificacionMapper.toResponse(n));
        }
        return creadas;
    }

    // ── Helpers ──────────────────────────────────────────────

    /** Envío simulado: en el MVP siempre tiene éxito (el gancho a un proveedor real es post-MVP). */
    private void procesarEnvio(Notificacion n) {
        n.setIntentos(n.getIntentos() + 1);
        n.setEstado(EstadoNotif.enviado);
        n.setEnviadoAt(OffsetDateTime.now());
        n.setErrorDetalle(null);
        LOG.infof("Notificación %s enviada (simulado) por canal %s", n.getId(), n.getCanal());
    }

    private Notificacion obtenerEntidad(UUID id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Notificación no encontrada: " + id, 404));
    }

    private ClienteRef obtenerCliente(UUID id) {
        try {
            return msClientesClient.obtener(id);
        } catch (Exception e) {
            throw new BusinessException("Cliente no encontrado: " + id, 404);
        }
    }

    private List<CuotaRef> listarCuotas(UUID arrendamientoId) {
        try {
            return msArrendamientosClient.listarCuotas(arrendamientoId);
        } catch (Exception e) {
            throw new BusinessException("Arrendamiento no encontrado: " + arrendamientoId, 404);
        }
    }

    private String nombreEmpresa() {
        try {
            return msConfigClient.obtener("nombre_empresa").getValor();
        } catch (Exception e) {
            return "Sistema de Alquileres";
        }
    }
}
