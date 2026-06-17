package com.rental.inmuebles.repository;

import com.rental.inmuebles.domain.entity.MantenimientoInmueble;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class MantenimientoInmuebleRepository
        implements PanacheRepositoryBase<MantenimientoInmueble, UUID> {

    public List<MantenimientoInmueble> listByInmueble(UUID inmuebleId) {
        return list("inmuebleId", Sort.by("fechaSolicitud").descending(), inmuebleId);
    }
}
