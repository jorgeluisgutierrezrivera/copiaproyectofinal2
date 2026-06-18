package com.rental.auditoria.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaRequest {

    @NotBlank(message = "La tabla es requerida")
    private String tabla;

    @NotNull(message = "El registro es requerido")
    private UUID registroId;

    @NotBlank(message = "La acción es requerida")
    private String accion;

    private Map<String, Object> datosAnt;
    private Map<String, Object> datosNuevo;
    private String ipAddress;
}
