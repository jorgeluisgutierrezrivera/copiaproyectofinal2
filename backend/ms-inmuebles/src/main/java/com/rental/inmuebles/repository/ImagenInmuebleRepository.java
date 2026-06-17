package com.rental.inmuebles.repository;

import com.rental.inmuebles.domain.entity.ImagenInmueble;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ImagenInmuebleRepository implements PanacheRepositoryBase<ImagenInmueble, UUID> {

    public List<ImagenInmueble> listByInmueble(UUID inmuebleId) {
        return list("inmuebleId", Sort.by("orden"), inmuebleId);
    }
}
