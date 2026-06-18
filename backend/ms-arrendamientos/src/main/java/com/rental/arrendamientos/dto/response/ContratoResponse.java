package com.rental.arrendamientos.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ContratoResponse {
    private UUID id;
    private UUID arrendamientoId;
    private String nroContrato;
    private boolean firmadoCliente;
    private boolean firmadoAgente;
    private OffsetDateTime createdAt;
}
