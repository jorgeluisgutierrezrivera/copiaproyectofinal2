package com.rental.arrendamientos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InmuebleRef {
    private UUID id;
    private String estado;
    private BigDecimal precioMes;
    private BigDecimal depositoGarantia;
}
