package com.rental.vehiculos.dto.response;

import com.rental.vehiculos.domain.enums.EstadoVehiculo;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehiculoDetalleResponse {
    private UUID id;
    private UUID categoriaId;
    private String marca;
    private String modelo;
    private short anio;
    private String placa;
    private String color;
    private String nroChasis;
    private String nroMotor;
    private String tipoCombustible;
    private BigDecimal capacidadTanque;
    private int kilometrajeActual;
    private EstadoVehiculo estado;
    private String imagenPrincipalUrl;
    private String ubicacionActual;
    private String notas;
    private boolean activo;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
