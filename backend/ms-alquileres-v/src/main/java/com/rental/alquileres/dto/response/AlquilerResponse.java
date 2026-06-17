package com.rental.alquileres.dto.response;

import com.rental.alquileres.domain.enums.EstadoAlquilerV;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AlquilerResponse {
    private UUID id;
    private UUID clienteId;
    private UUID vehiculoId;
    private LocalDate fechaInicio;
    private LocalDate fechaFinPrevista;
    private EstadoAlquilerV estado;
    private BigDecimal precioDia;
    private BigDecimal totalEstimado;
    private BigDecimal totalFinal;
    private OffsetDateTime createdAt;
}
