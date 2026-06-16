package com.rental.auth.repository;

import com.rental.auth.domain.entity.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepositoryBase<Usuario, UUID> {

    public Optional<Usuario> findByKeycloakSub(String sub) {
        return find("keycloakSub", sub).firstResultOptional();
    }

    public boolean existsByKeycloakSub(String sub) {
        return count("keycloakSub", sub) > 0;
    }

    public boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }
}
