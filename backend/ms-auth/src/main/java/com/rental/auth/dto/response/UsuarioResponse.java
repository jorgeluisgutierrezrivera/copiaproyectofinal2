package com.rental.auth.dto.response;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UsuarioResponse {
    private UUID id;
    private String keycloakSub;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private boolean activo;
    private RolResumen rol;
    private List<String> permisos;
    private OffsetDateTime ultimoAcceso;
}
