package com.rental.clientes.dto.response;

import com.rental.clientes.domain.enums.EstadoCliente;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HistorialResponse {
    private UUID id;
    private EstadoCliente estadoAnt;
    private EstadoCliente estadoNuevo;
    private String motivo;
    private UUID cambiadoPor;
    private OffsetDateTime createdAt;
}
