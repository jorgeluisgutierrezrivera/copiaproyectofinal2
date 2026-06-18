package com.rental.arrendamientos.dto.request;

import com.rental.arrendamientos.domain.enums.TipoInspeccion;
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
public class InspeccionRequest {

    @NotNull(message = "El tipo es requerido")
    private TipoInspeccion tipo;

    @NotNull(message = "La fecha es requerida")
    private LocalDate fecha;

    private String descripcion;

    @Size(max = 30)
    private String condicionGeneral;

    private String fotosUrl;
    private String observaciones;
}
