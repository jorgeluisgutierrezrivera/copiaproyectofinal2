package com.rental.notificaciones.dto.response;

import com.rental.notificaciones.domain.enums.CanalNotif;
import com.rental.notificaciones.domain.enums.EstadoNotif;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificacionResponse {
    private UUID id;
    private UUID clienteId;
    private CanalNotif canal;
    private String tipoOrigen;
    private UUID referenciaId;
    private String asunto;
    private String mensaje;
    private EstadoNotif estado;
    private int intentos;
    private OffsetDateTime enviadoAt;
    private String errorDetalle;
    private OffsetDateTime createdAt;
}
