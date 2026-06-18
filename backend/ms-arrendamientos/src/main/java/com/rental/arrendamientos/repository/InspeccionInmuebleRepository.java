package com.rental.arrendamientos.repository;

import com.rental.arrendamientos.domain.entity.InspeccionInmueble;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class InspeccionInmuebleRepository
        implements PanacheRepositoryBase<InspeccionInmueble, UUID> {

    public List<InspeccionInmueble> listByArrendamiento(UUID arrendamientoId) {
        return list("arrendamientoId", Sort.by("fecha").descending(), arrendamientoId);
    }
}
