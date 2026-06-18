package com.rental.arrendamientos.dto.response;

import com.rental.arrendamientos.domain.enums.EstadoArrend;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ArrendamientoResponse {
    private UUID id;
    private UUID clienteId;
    private UUID inmuebleId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal canonMensual;
    private EstadoArrend estado;
    private OffsetDateTime createdAt;
}
