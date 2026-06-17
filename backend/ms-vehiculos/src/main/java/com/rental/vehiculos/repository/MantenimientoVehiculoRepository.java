package com.rental.vehiculos.repository;

import com.rental.vehiculos.domain.entity.MantenimientoVehiculo;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class MantenimientoVehiculoRepository
        implements PanacheRepositoryBase<MantenimientoVehiculo, UUID> {

    public List<MantenimientoVehiculo> listByVehiculo(UUID vehiculoId) {
        return list("vehiculoId", Sort.by("fechaEntrada").descending(), vehiculoId);
    }
}
