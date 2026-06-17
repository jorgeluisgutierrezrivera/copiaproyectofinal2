package com.rental.vehiculos.dto.request;

import com.rental.vehiculos.domain.enums.TipoMantenimiento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MantenimientoRequest {

    @NotNull(message = "El tipo es requerido")
    private TipoMantenimiento tipo;

    @NotBlank(message = "La descripción es requerida")
    private String descripcion;

    @Size(max = 120)
    private String taller;

    @NotNull(message = "La fecha de entrada es requerida")
    private LocalDate fechaEntrada;

    private Integer kmEntrada;
    private String facturaUrl;
}
