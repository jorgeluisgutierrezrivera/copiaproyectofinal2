package com.rental.inmuebles.repository;

import com.rental.inmuebles.domain.entity.TipoInmueble;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class TipoInmuebleRepository implements PanacheRepositoryBase<TipoInmueble, UUID> {

    public List<TipoInmueble> listarTodos() {
        return listAll(Sort.by("nombre"));
    }

    public boolean existsByNombre(String nombre) {
        return count("nombre", nombre) > 0;
    }
}
