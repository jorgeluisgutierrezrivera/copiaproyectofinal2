package com.rental.auditoria.mapper;

import com.rental.auditoria.domain.entity.Auditoria;
import com.rental.auditoria.dto.response.AuditoriaResponse;

public final class AuditoriaMapper {

    private AuditoriaMapper() {
    }

    public static AuditoriaResponse toResponse(Auditoria a) {
        return AuditoriaResponse.builder()
                .id(a.getId()).usuarioId(a.getUsuarioId()).tabla(a.getTabla())
                .registroId(a.getRegistroId()).accion(a.getAccion())
                .datosAnt(a.getDatosAnt()).datosNuevo(a.getDatosNuevo())
                .ipAddress(a.getIpAddress()).createdAt(a.getCreatedAt())
                .build();
    }
}
