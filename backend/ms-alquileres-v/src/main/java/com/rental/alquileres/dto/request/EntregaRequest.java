package com.rental.alquileres.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntregaRequest {

    @NotNull(message = "El km de salida es requerido")
    @PositiveOrZero
    private Integer kmSalida;

    private BigDecimal combustibleSalida;
    private String lugarEntrega;
}
