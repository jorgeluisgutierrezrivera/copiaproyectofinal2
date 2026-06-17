package com.rental.vehiculos.dto.response;

import com.rental.vehiculos.domain.enums.EstadoVehiculo;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehiculoResponse {
    private UUID id;
    private UUID categoriaId;
    private String marca;
    private String modelo;
    private short anio;
    private String placa;
    private String color;
    private EstadoVehiculo estado;
    private int kilometrajeActual;
    private String imagenPrincipalUrl;
    private OffsetDateTime createdAt;
}
