package com.rental.notificaciones.mapper;

import com.rental.notificaciones.domain.entity.Notificacion;
import com.rental.notificaciones.dto.response.NotificacionResponse;

public final class NotificacionMapper {

    private NotificacionMapper() {
    }

    public static NotificacionResponse toResponse(Notificacion n) {
        return NotificacionResponse.builder()
                .id(n.getId()).clienteId(n.getClienteId()).canal(n.getCanal())
                .tipoOrigen(n.getTipoOrigen()).referenciaId(n.getReferenciaId())
                .asunto(n.getAsunto()).mensaje(n.getMensaje()).estado(n.getEstado())
                .intentos(n.getIntentos()).enviadoAt(n.getEnviadoAt()).errorDetalle(n.getErrorDetalle())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
