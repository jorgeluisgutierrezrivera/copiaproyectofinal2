package com.rental.vehiculos.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiculoRequest {

    @NotNull(message = "La categoría es requerida")
    private UUID categoriaId;

    @NotBlank(message = "La marca es requerida")
    @Size(max = 60)
    private String marca;

    @NotBlank(message = "El modelo es requerido")
    @Size(max = 60)
    private String modelo;

    @NotNull(message = "El año es requerido")
    @Min(1950)
    @Max(2100)
    private Short anio;

    @NotBlank(message = "La placa es requerida")
    @Size(max = 20)
    private String placa;

    @Size(max = 40)
    private String color;

    @Size(max = 60)
    private String nroChasis;

    @Size(max = 60)
    private String nroMotor;

    @Size(max = 30)
    private String tipoCombustible;

    private BigDecimal capacidadTanque;
    private String imagenPrincipalUrl;

    @Size(max = 200)
    private String ubicacionActual;

    private String notas;
}
