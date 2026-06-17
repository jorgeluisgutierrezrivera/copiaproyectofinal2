package com.rental.inmuebles.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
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
public class InmuebleRequest {

    @NotNull(message = "El tipo es requerido")
    private UUID tipoId;

    @NotBlank(message = "El nombre es requerido")
    @Size(max = 150)
    private String nombre;

    private String descripcion;

    @NotBlank(message = "La dirección es requerida")
    private String direccion;

    @NotBlank(message = "La ciudad es requerida")
    @Size(max = 100)
    private String ciudad;

    @Size(max = 100)
    private String departamento;

    @Size(max = 100)
    private String pais;

    private BigDecimal latitud;
    private BigDecimal longitud;
    private BigDecimal areaM2;

    @PositiveOrZero
    private Integer habitaciones;

    @PositiveOrZero
    private Integer banos;

    @PositiveOrZero
    private Integer mediosBanos;

    @PositiveOrZero
    private Integer parqueos;

    @PositiveOrZero
    private Integer pisos;

    private Boolean amoblado;

    @NotNull(message = "El precio mensual es requerido")
    @Positive(message = "El precio mensual debe ser positivo")
    private BigDecimal precioMes;

    @PositiveOrZero
    private BigDecimal depositoGarantia;

    @PositiveOrZero
    private Integer mesesDeposito;

    private String imagenPrincipalUrl;
    private String notasInternas;

    @Size(max = 200)
    private String propietarioNombre;

    @Size(max = 200)
    private String propietarioContacto;
}
