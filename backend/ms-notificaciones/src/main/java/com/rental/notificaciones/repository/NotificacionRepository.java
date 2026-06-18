package com.rental.notificaciones.repository;

import com.rental.notificaciones.domain.entity.Notificacion;
import com.rental.notificaciones.domain.enums.CanalNotif;
import com.rental.notificaciones.domain.enums.EstadoNotif;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.UUID;

@ApplicationScoped
public class NotificacionRepository implements PanacheRepositoryBase<Notificacion, UUID> {

    public PanacheQuery<Notificacion> buscar(EstadoNotif estado, UUID clienteId, CanalNotif canal) {
        StringBuilder ql = new StringBuilder("1=1");
        Parameters params = new Parameters();
        if (estado != null) {
            ql.append(" and estado = :estado");
            params.and("estado", estado);
        }
        if (clienteId != null) {
            ql.append(" and clienteId = :cli");
            params.and("cli", clienteId);
        }
        if (canal != null) {
            ql.append(" and canal = :canal");
            params.and("canal", canal);
        }
        return find(ql.toString(), Sort.by("createdAt").descending(), params);
    }
}
