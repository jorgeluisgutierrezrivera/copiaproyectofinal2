package com.rental.vehiculos.repository;

import com.rental.vehiculos.domain.entity.CategoriaVehiculo;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CategoriaVehiculoRepository implements PanacheRepositoryBase<CategoriaVehiculo, UUID> {

    public List<CategoriaVehiculo> listarTodas() {
        return listAll(Sort.by("nombre"));
    }

    public boolean existsByNombre(String nombre) {
        return count("nombre", nombre) > 0;
    }
}
