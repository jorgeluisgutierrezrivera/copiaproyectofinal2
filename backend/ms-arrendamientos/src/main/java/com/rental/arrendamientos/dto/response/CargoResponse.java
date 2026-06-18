package com.rental.arrendamientos.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CargoResponse {
    private UUID id;
    private UUID arrendamientoId;
    private String concepto;
    private BigDecimal monto;
    private String motivo;
    private OffsetDateTime createdAt;
}
