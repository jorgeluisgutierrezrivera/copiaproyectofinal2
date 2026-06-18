package com.rental.arrendamientos.repository;

import com.rental.arrendamientos.domain.entity.CuotaArrendamiento;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CuotaArrendamientoRepository
        implements PanacheRepositoryBase<CuotaArrendamiento, UUID> {

    public List<CuotaArrendamiento> listByArrendamiento(UUID arrendamientoId) {
        return list("arrendamientoId", Sort.by("anio").and("mes"), arrendamientoId);
    }
}
