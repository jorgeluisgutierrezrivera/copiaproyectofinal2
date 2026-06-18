package com.rental.notificaciones.dto.request;

import com.rental.notificaciones.domain.enums.CanalNotif;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificacionRequest {

    @NotNull(message = "El cliente es requerido")
    private UUID clienteId;

    @NotNull(message = "El canal es requerido")
    private CanalNotif canal;

    private String asunto;

    @NotBlank(message = "El mensaje es requerido")
    private String mensaje;

    private String tipoOrigen;
    private UUID referenciaId;
}
