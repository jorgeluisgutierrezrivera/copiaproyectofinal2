package com.rental.arrendamientos.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class ArrendamientoRequest {

    @NotNull(message = "El cliente es requerido")
    private UUID clienteId;

    @NotNull(message = "El inmueble es requerido")
    private UUID inmuebleId;

    @NotNull(message = "La fecha de inicio es requerida")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin es requerida")
    private LocalDate fechaFin;

    /** Opcional: si no se envía, se toma el precio_mes del inmueble. */
    private BigDecimal canonMensual;

    private BigDecimal depositoPagado;

    @Min(value = 1, message = "El día de cobro debe estar entre 1 y 28")
    @Max(value = 28, message = "El día de cobro debe estar entre 1 y 28")
    private Integer diaCobro;

    private BigDecimal incrementoAnual;
    private String observaciones;
}
