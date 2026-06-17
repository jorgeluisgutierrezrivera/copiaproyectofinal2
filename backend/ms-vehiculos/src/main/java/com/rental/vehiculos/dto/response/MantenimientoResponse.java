package com.rental.vehiculos.dto.response;

import com.rental.vehiculos.domain.enums.TipoMantenimiento;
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
    private UUID vehiculoId;
    private TipoMantenimiento tipo;
    private String descripcion;
    private String taller;
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private Integer kmEntrada;
    private BigDecimal costo;
    private UUID registradoPor;
    private OffsetDateTime createdAt;
}
