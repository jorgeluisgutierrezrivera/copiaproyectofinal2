package com.rental.arrendamientos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClienteRef {
    private UUID id;
    private boolean listaNegra;
    private String estado;
    private String nombre;
    private String apellido;
}
