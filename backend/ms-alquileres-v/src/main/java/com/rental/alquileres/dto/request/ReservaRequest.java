package com.rental.alquileres.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservaRequest {

    @NotNull(message = "El cliente es requerido")
    private UUID clienteId;

    @NotNull(message = "El vehículo es requerido")
    private UUID vehiculoId;

    @NotNull(message = "La fecha de inicio es requerida")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin prevista es requerida")
    private LocalDate fechaFinPrevista;

    private BigDecimal depositoCobrado;
    private String lugarEntrega;
    private String observaciones;
}
