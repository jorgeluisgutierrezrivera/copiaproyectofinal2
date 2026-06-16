package com.rental.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Set;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UsuarioServiceTest {

    @Inject
    UsuarioService service;

    @Test
    void mapeaRolPorMayorPrecedencia() {
        assertEquals("admin", service.mapearRol(Set.of("supervisor", "admin")));
        assertEquals("super_admin", service.mapearRol(Set.of("admin", "super_admin")));
        assertEquals("agente_inmuebles", service.mapearRol(Set.of("agente_inmuebles")));
    }

    @Test
    void rolPorDefectoCuandoNoHayRealmRolesReconocidos() {
        assertEquals("supervisor", service.mapearRol(Set.of()));
        assertEquals("supervisor", service.mapearRol(Set.of("rol_desconocido")));
    }
}
