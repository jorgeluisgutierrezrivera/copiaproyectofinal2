package com.rental.auditoria.dto.response;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuditoriaResponse {
    private UUID id;
    private UUID usuarioId;
    private String tabla;
    private UUID registroId;
    private String accion;
    private Map<String, Object> datosAnt;
    private Map<String, Object> datosNuevo;
    private String ipAddress;
    private OffsetDateTime createdAt;
}
