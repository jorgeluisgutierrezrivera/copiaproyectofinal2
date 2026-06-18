package com.rental.auditoria.service;

import com.rental.auditoria.client.MsAuthClient;
import com.rental.auditoria.client.dto.UsuarioRef;
import com.rental.auditoria.domain.entity.Auditoria;
import com.rental.auditoria.dto.request.AuditoriaRequest;
import com.rental.auditoria.dto.response.AuditoriaResponse;
import com.rental.auditoria.dto.response.PageResponse;
import com.rental.auditoria.exception.BusinessException;
import com.rental.auditoria.mapper.AuditoriaMapper;
import com.rental.auditoria.repository.AuditoriaRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class AuditoriaService {

    @Inject
    AuditoriaRepository repository;

    @Inject
    @RestClient
    MsAuthClient msAuthClient;

    @Transactional
    public PageResponse<AuditoriaResponse> listar(int page, int size, String tabla, UUID usuarioId,
            String accion, UUID registroId, LocalDate desde, LocalDate hasta) {
        OffsetDateTime desdeTs = desde != null ? desde.atStartOfDay().atOffset(ZoneOffset.UTC) : null;
        OffsetDateTime hastaTs = hasta != null ? hasta.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC) : null;
        var query = repository.buscar(tabla, usuarioId, accion, registroId, desdeTs, hastaTs);
        long total = query.count();
        List<AuditoriaResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(AuditoriaMapper::toResponse).toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public AuditoriaResponse obtener(UUID id) {
        return AuditoriaMapper.toResponse(obtenerEntidad(id));
    }

    @Transactional
    public List<AuditoriaResponse> lineaDeTiempo(String tabla, UUID registroId) {
        return repository.listByRegistro(tabla, registroId).stream()
                .map(AuditoriaMapper::toResponse).toList();
    }

    @Transactional
    public AuditoriaResponse registrar(AuditoriaRequest req) {
        Auditoria a = Auditoria.builder()
                .usuarioId(usuarioActualId()).tabla(req.getTabla()).registroId(req.getRegistroId())
                .accion(req.getAccion()).datosAnt(req.getDatosAnt()).datosNuevo(req.getDatosNuevo())
                .ipAddress(req.getIpAddress())
                .build();
        repository.persist(a);
        return AuditoriaMapper.toResponse(a);
    }

    private Auditoria obtenerEntidad(UUID id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Registro de auditoría no encontrado: " + id, 404));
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
