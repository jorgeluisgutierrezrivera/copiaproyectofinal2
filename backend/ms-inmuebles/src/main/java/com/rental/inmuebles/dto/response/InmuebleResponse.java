package com.rental.inmuebles.dto.response;

import com.rental.inmuebles.domain.enums.EstadoInmueble;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InmuebleResponse {
    private UUID id;
    private UUID tipoId;
    private String nombre;
    private String ciudad;
    private String direccion;
    private int habitaciones;
    private int banos;
    private BigDecimal precioMes;
    private EstadoInmueble estado;
    private String imagenPrincipalUrl;
    private OffsetDateTime createdAt;
}
