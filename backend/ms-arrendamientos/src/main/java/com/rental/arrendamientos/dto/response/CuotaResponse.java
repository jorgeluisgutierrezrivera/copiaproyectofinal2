package com.rental.arrendamientos.dto.response;

import com.rental.arrendamientos.domain.enums.EstadoCuota;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CuotaResponse {
    private UUID id;
    private UUID arrendamientoId;
    private int mes;
    private int anio;
    private LocalDate fechaVencimiento;
    private BigDecimal monto;
    private BigDecimal montoMora;
    private int diasMora;
    private EstadoCuota estado;
    private OffsetDateTime pagadaAt;
}
