package com.rental.auth.repository;

import com.rental.auth.domain.entity.SesionUsuario;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.OffsetDateTime;
import java.util.UUID;

@ApplicationScoped
public class SesionUsuarioRepository implements PanacheRepositoryBase<SesionUsuario, UUID> {

    /** ¿Hay una sesión activa para el usuario iniciada después de `desde`? */
    public boolean haySesionRecienteActiva(UUID usuarioId, OffsetDateTime desde) {
        return count("usuario.id = ?1 and activa = true and iniciadaAt >= ?2", usuarioId, desde) > 0;
    }
}
