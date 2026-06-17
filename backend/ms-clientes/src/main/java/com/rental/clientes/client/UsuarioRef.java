package com.rental.clientes.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;
import lombok.Data;

/** Proyección mínima del usuario devuelto por ms-auth /usuarios/me. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsuarioRef {
    private UUID id;
    private String nombre;
    private String apellido;
    private String email;
}
