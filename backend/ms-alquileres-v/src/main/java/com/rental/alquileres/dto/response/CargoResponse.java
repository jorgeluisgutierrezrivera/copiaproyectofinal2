package com.rental.alquileres.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CargoResponse {
    private UUID id;
    private UUID alquilerId;
    private String concepto;
    private BigDecimal monto;
    private String motivo;
    private OffsetDateTime createdAt;
}
