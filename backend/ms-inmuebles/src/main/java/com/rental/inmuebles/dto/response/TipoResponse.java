package com.rental.inmuebles.dto.response;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TipoResponse {
    private UUID id;
    private String nombre;
    private String descripcion;
    private boolean activo;
}
