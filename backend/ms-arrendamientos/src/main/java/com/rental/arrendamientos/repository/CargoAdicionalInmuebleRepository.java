package com.rental.arrendamientos.repository;

import com.rental.arrendamientos.domain.entity.CargoAdicionalInmueble;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CargoAdicionalInmuebleRepository
        implements PanacheRepositoryBase<CargoAdicionalInmueble, UUID> {

    public List<CargoAdicionalInmueble> listByArrendamiento(UUID arrendamientoId) {
        return list("arrendamientoId", Sort.by("createdAt"), arrendamientoId);
    }
}
