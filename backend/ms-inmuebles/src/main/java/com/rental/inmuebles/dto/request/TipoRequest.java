package com.rental.inmuebles.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoRequest {

    @NotBlank(message = "El nombre es requerido")
    @Size(max = 80)
    private String nombre;

    private String descripcion;
}
