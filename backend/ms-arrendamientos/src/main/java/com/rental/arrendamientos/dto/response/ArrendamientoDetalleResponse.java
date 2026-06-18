package com.rental.arrendamientos.dto.response;

import com.rental.arrendamientos.domain.enums.EstadoArrend;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ArrendamientoDetalleResponse {
    private UUID id;
    private UUID clienteId;
    private UUID inmuebleId;
    private UUID usuarioId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal canonMensual;
    private BigDecimal depositoPagado;
    private int diaCobro;
    private BigDecimal incrementoAnual;
    private EstadoArrend estado;
    private String motivoFin;
    private String observaciones;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
