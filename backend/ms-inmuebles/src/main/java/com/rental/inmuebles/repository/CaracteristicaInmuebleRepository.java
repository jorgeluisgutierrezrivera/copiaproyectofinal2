package com.rental.inmuebles.repository;

import com.rental.inmuebles.domain.entity.CaracteristicaInmueble;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CaracteristicaInmuebleRepository
        implements PanacheRepositoryBase<CaracteristicaInmueble, UUID> {

    public List<CaracteristicaInmueble> listByInmueble(UUID inmuebleId) {
        return list("inmuebleId", Sort.by("caracteristica"), inmuebleId);
    }
}
