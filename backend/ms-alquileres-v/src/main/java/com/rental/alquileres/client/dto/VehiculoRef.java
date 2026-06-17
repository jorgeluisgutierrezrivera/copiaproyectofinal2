package com.rental.alquileres.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VehiculoRef {
    private UUID id;
    private UUID categoriaId;
    private String estado;
    private int kilometrajeActual;
}
