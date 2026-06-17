package com.rental.alquileres.repository;

import com.rental.alquileres.domain.entity.ContratoVehiculo;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ContratoVehiculoRepository implements PanacheRepositoryBase<ContratoVehiculo, UUID> {

    public Optional<ContratoVehiculo> findByAlquiler(UUID alquilerId) {
        return find("alquilerId", alquilerId).firstResultOptional();
    }
}
