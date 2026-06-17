package com.rental.vehiculos.dto.request;

import com.rental.vehiculos.domain.enums.EstadoVehiculo;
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
    private EstadoVehiculo estado;
}
