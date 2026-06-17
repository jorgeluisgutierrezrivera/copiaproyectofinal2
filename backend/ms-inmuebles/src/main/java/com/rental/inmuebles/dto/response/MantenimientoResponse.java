package com.rental.inmuebles.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MantenimientoResponse {
    private UUID id;
    private UUID inmuebleId;
    private String descripcion;
    private String tipo;
    private LocalDate fechaSolicitud;
    private LocalDate fechaEjecucion;
    private String proveedor;
    private BigDecimal costo;
    private UUID registradoPor;
    private OffsetDateTime createdAt;
}
