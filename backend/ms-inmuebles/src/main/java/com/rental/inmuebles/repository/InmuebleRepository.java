package com.rental.inmuebles.repository;

import com.rental.inmuebles.domain.entity.Inmueble;
import com.rental.inmuebles.domain.enums.EstadoInmueble;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.UUID;

@ApplicationScoped
public class InmuebleRepository implements PanacheRepositoryBase<Inmueble, UUID> {

    public boolean existeTipoUsado(UUID tipoId) {
        return count("tipoId", tipoId) > 0;
    }

    public PanacheQuery<Inmueble> buscar(EstadoInmueble estado, UUID tipoId, String ciudad, String q) {
        StringBuilder ql = new StringBuilder("1=1");
        Parameters params = new Parameters();
        if (estado != null) {
            ql.append(" and estado = :estado");
            params.and("estado", estado);
        }
        if (tipoId != null) {
            ql.append(" and tipoId = :tipo");
            params.and("tipo", tipoId);
        }
        if (ciudad != null && !ciudad.isBlank()) {
            ql.append(" and lower(ciudad) = :ciudad");
            params.and("ciudad", ciudad.toLowerCase());
        }
        if (q != null && !q.isBlank()) {
            ql.append(" and (lower(nombre) like :q or lower(direccion) like :q)");
            params.and("q", "%" + q.toLowerCase() + "%");
        }
        return find(ql.toString(), Sort.by("nombre"), params);
    }
}
