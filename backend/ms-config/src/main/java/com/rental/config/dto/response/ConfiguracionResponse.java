package com.rental.config.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConfiguracionResponse {
    private UUID id;
    private String clave;
    private String valor;
    private String descripcion;
    private OffsetDateTime updatedAt;
}
