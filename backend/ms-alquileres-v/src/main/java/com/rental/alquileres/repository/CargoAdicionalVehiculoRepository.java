package com.rental.alquileres.repository;

import com.rental.alquileres.domain.entity.CargoAdicionalVehiculo;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CargoAdicionalVehiculoRepository
        implements PanacheRepositoryBase<CargoAdicionalVehiculo, UUID> {

    public List<CargoAdicionalVehiculo> listByAlquiler(UUID alquilerId) {
        return list("alquilerId", Sort.by("createdAt"), alquilerId);
    }
}
