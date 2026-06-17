package com.rental.alquileres.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CategoriaRef {
    private UUID id;
    private BigDecimal precioDia;
    private BigDecimal deposito;
    private int kmLibreDia;
    private BigDecimal costoKmExtra;
}
