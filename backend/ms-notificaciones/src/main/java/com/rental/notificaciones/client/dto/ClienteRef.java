package com.rental.notificaciones.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClienteRef {
    private UUID id;
    private String nombre;
    private String apellido;
    private String email;
}
