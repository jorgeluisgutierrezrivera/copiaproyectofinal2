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
public class CaracteristicaRequest {

    @NotBlank(message = "La característica es requerida")
    @Size(max = 100)
    private String caracteristica;
}
