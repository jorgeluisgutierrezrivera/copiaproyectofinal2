package com.rental.alquileres.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DevolucionRequest {

    @NotNull(message = "El km de retorno es requerido")
    @PositiveOrZero
    private Integer kmRetorno;

    private BigDecimal combustibleRetorno;

    @NotNull(message = "La fecha de fin real es requerida")
    private LocalDate fechaFinReal;

    private String lugarDevolucion;
}
