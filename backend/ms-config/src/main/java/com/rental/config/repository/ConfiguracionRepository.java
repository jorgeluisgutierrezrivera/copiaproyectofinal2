package com.rental.config.repository;

import com.rental.config.domain.entity.Configuracion;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ConfiguracionRepository implements PanacheRepositoryBase<Configuracion, UUID> {

    public Optional<Configuracion> findByClave(String clave) {
        return find("clave", clave).firstResultOptional();
    }

    public boolean existsByClave(String clave) {
        return count("clave", clave) > 0;
    }
}
