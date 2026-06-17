package com.rental.vehiculos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaRequest {

    @NotBlank(message = "El nombre es requerido")
    @Size(max = 80)
    private String nombre;

    private String descripcion;

    @NotNull(message = "El precio por día es requerido")
    @Positive(message = "El precio por día debe ser positivo")
    private BigDecimal precioDia;

    private BigDecimal precioSemana;
    private BigDecimal precioMes;

    @PositiveOrZero
    private BigDecimal deposito;

    private Integer kmLibreDia;

    @PositiveOrZero
    private BigDecimal costoKmExtra;

    private Integer pasajerosMax;
}
