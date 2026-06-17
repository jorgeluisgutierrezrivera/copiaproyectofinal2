package com.rental.inmuebles.dto.request;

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

    @NotBlank(message = "La descripción es requerida")
    private String descripcion;

    @Size(max = 60)
    private String tipo;

    @NotNull(message = "La fecha de solicitud es requerida")
    private LocalDate fechaSolicitud;

    @Size(max = 120)
    private String proveedor;

    private String facturaUrl;
}
