package com.rental.arrendamientos.repository;

import com.rental.arrendamientos.domain.entity.Arrendamiento;
import com.rental.arrendamientos.domain.enums.EstadoArrend;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.UUID;

@ApplicationScoped
public class ArrendamientoRepository implements PanacheRepositoryBase<Arrendamiento, UUID> {

    /** ¿El inmueble ya tiene un arrendamiento activo/en_mora? */
    public boolean tieneArrendamientoVigente(UUID inmuebleId) {
        return count(
                "inmuebleId = :i and estado in :estados",
                Parameters.with("i", inmuebleId)
                        .and("estados", java.util.List.of(EstadoArrend.activo, EstadoArrend.en_mora)))
                > 0;
    }

    public PanacheQuery<Arrendamiento> buscar(EstadoArrend estado, UUID clienteId, UUID inmuebleId) {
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
        if (inmuebleId != null) {
            ql.append(" and inmuebleId = :inm");
            params.and("inm", inmuebleId);
        }
        return find(ql.toString(), Sort.by("createdAt").descending(), params);
    }
}
