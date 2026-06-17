package com.rental.vehiculos.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KilometrajeRequest {
    @NotNull(message = "El kilometraje es requerido")
    @PositiveOrZero
    private Integer kilometraje;
}
