package com.rental.vehiculos.dto.request;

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
public class ImagenRequest {

    @NotBlank(message = "La URL es requerida")
    private String url;

    @Size(max = 120)
    private String descripcion;

    private Short orden;
}
