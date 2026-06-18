package com.rental.notificaciones.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CuotaRef {
    private UUID id;
    private int mes;
    private int anio;
    private BigDecimal monto;
    private String estado;
}
