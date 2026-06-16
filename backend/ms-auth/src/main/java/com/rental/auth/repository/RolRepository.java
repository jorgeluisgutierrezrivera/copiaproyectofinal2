package com.rental.auth.repository;

import com.rental.auth.domain.entity.Rol;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class RolRepository implements PanacheRepositoryBase<Rol, UUID> {

    public Optional<Rol> findByNombre(String nombre) {
        return find("nombre", nombre).firstResultOptional();
    }
}
