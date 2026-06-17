package com.rental.vehiculos.repository;

import com.rental.vehiculos.domain.entity.ImagenVehiculo;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ImagenVehiculoRepository implements PanacheRepositoryBase<ImagenVehiculo, UUID> {

    public List<ImagenVehiculo> listByVehiculo(UUID vehiculoId) {
        return list("vehiculoId", Sort.by("orden"), vehiculoId);
    }
}
