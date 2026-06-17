package com.rental.alquileres.repository;

import com.rental.alquileres.domain.entity.AlquilerVehiculo;
import com.rental.alquileres.domain.enums.EstadoAlquilerV;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.UUID;

@ApplicationScoped
public class AlquilerVehiculoRepository implements PanacheRepositoryBase<AlquilerVehiculo, UUID> {

    /** ¿El vehículo ya tiene un alquiler reservado/activo que se solapa con [inicio, fin]? */
    public boolean haySolape(UUID vehiculoId, LocalDate inicio, LocalDate fin) {
        return count(
                "vehiculoId = :v and estado in :estados and fechaInicio <= :fin and fechaFinPrevista >= :inicio",
                Parameters.with("v", vehiculoId)
                        .and("estados", java.util.List.of(EstadoAlquilerV.reservado, EstadoAlquilerV.activo))
                        .and("inicio", inicio)
                        .and("fin", fin))
                > 0;
    }

    public PanacheQuery<AlquilerVehiculo> buscar(EstadoAlquilerV estado, UUID clienteId, UUID vehiculoId) {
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
        if (vehiculoId != null) {
            ql.append(" and vehiculoId = :veh");
            params.and("veh", vehiculoId);
        }
        return find(ql.toString(), Sort.by("createdAt").descending(), params);
    }
}
