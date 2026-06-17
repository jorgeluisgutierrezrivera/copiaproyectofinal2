package com.rental.alquileres.dto.response;

import com.rental.alquileres.domain.enums.EstadoAlquilerV;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AlquilerDetalleResponse {
    private UUID id;
    private UUID clienteId;
    private UUID vehiculoId;
    private UUID usuarioId;
    private LocalDate fechaInicio;
    private LocalDate fechaFinPrevista;
    private LocalDate fechaFinReal;
    private BigDecimal precioDia;
    private BigDecimal depositoCobrado;
    private BigDecimal totalEstimado;
    private BigDecimal totalFinal;
    private int kmSalida;
    private Integer kmRetorno;
    private BigDecimal combustibleSalida;
    private BigDecimal combustibleRetorno;
    private EstadoAlquilerV estado;
    private String lugarEntrega;
    private String lugarDevolucion;
    private String observaciones;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
