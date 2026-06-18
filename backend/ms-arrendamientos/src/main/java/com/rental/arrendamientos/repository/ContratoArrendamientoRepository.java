package com.rental.arrendamientos.repository;

import com.rental.arrendamientos.domain.entity.ContratoArrendamiento;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ContratoArrendamientoRepository
        implements PanacheRepositoryBase<ContratoArrendamiento, UUID> {

    public Optional<ContratoArrendamiento> findByArrendamiento(UUID arrendamientoId) {
        return find("arrendamientoId", arrendamientoId).firstResultOptional();
    }
}
