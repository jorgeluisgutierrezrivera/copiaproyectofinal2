package com.rental.config.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfiguracionRequest {

    @NotBlank(message = "La clave es requerida")
    @Size(max = 80, message = "La clave no puede exceder 80 caracteres")
    @Pattern(regexp = "^[a-z0-9_]+$", message = "La clave solo admite minúsculas, dígitos y guion bajo")
    private String clave;

    @NotBlank(message = "El valor es requerido")
    private String valor;

    @Size(max = 255, message = "La descripción no puede exceder 255 caracteres")
    private String descripcion;
}
