package com.rental.arrendamientos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsuarioRef {
    private UUID id;
    private String nombre;
    private String apellido;
    private String email;
}
