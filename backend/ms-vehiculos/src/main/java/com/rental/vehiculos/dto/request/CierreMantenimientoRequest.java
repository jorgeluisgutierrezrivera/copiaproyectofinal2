package com.rental.vehiculos.dto.request;

import jakarta.validation.constraints.NotNull;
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
public class CierreMantenimientoRequest {

    @NotNull(message = "La fecha de salida es requerida")
    private LocalDate fechaSalida;

    private BigDecimal costo;
}
