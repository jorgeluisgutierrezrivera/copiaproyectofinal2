package com.rental.auditoria.repository;

import com.rental.auditoria.domain.entity.Auditoria;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class AuditoriaRepository implements PanacheRepositoryBase<Auditoria, UUID> {

    public PanacheQuery<Auditoria> buscar(String tabla, UUID usuarioId, String accion, UUID registroId,
            OffsetDateTime desde, OffsetDateTime hasta) {
        StringBuilder ql = new StringBuilder("1=1");
        Parameters params = new Parameters();
        if (tabla != null && !tabla.isBlank()) {
            ql.append(" and tabla = :tabla");
            params.and("tabla", tabla);
        }
        if (usuarioId != null) {
            ql.append(" and usuarioId = :usr");
            params.and("usr", usuarioId);
        }
        if (accion != null && !accion.isBlank()) {
            ql.append(" and accion = :accion");
            params.and("accion", accion);
        }
        if (registroId != null) {
            ql.append(" and registroId = :reg");
            params.and("reg", registroId);
        }
        if (desde != null) {
            ql.append(" and createdAt >= :desde");
            params.and("desde", desde);
        }
        if (hasta != null) {
            ql.append(" and createdAt < :hasta");
            params.and("hasta", hasta);
        }
        return find(ql.toString(), Sort.by("createdAt").descending(), params);
    }

    public List<Auditoria> listByRegistro(String tabla, UUID registroId) {
        return list("tabla = ?1 and registroId = ?2", Sort.by("createdAt").ascending(), tabla, registroId);
    }
}
