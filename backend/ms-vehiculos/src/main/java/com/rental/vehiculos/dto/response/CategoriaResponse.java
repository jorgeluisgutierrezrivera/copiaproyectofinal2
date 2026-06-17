package com.rental.vehiculos.dto.response;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoriaResponse {
    private UUID id;
    private String nombre;
    private String descripcion;
    private BigDecimal precioDia;
    private BigDecimal precioSemana;
    private BigDecimal precioMes;
    private BigDecimal deposito;
    private int kmLibreDia;
    private BigDecimal costoKmExtra;
    private int pasajerosMax;
    private boolean activo;
}
