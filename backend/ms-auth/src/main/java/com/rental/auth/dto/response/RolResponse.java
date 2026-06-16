package com.rental.auth.dto.response;

import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RolResponse {
    private UUID id;
    private String nombre;
    private String descripcion;
    private List<String> permisos;
}
