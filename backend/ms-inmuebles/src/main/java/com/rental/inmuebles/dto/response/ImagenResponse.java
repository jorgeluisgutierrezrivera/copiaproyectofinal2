package com.rental.inmuebles.dto.response;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImagenResponse {
    private UUID id;
    private UUID inmuebleId;
    private String url;
    private String descripcion;
    private short orden;
}
