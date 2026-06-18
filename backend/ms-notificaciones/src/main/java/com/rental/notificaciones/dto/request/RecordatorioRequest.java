package com.rental.notificaciones.dto.request;

import com.rental.notificaciones.domain.enums.CanalNotif;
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
public class RecordatorioRequest {

    @NotNull(message = "El arrendamiento es requerido")
    private UUID arrendamientoId;

    @NotNull(message = "El cliente es requerido")
    private UUID clienteId;

    private CanalNotif canal;
}
