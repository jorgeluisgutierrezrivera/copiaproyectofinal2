package com.rental.inmuebles.dto.request;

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

    @NotNull(message = "La fecha de ejecución es requerida")
    private LocalDate fechaEjecucion;

    private BigDecimal costo;
}
