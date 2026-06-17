package com.rental.inmuebles.dto.request;

import com.rental.inmuebles.domain.enums.EstadoInmueble;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoRequest {
    @NotNull(message = "El estado es requerido")
    private EstadoInmueble estado;
}
