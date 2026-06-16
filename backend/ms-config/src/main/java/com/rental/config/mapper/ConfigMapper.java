package com.rental.config.mapper;

import com.rental.config.domain.entity.Configuracion;
import com.rental.config.dto.request.ConfiguracionRequest;
import com.rental.config.dto.response.ConfiguracionResponse;

public final class ConfigMapper {

    private ConfigMapper() {
    }

    public static ConfiguracionResponse toResponse(Configuracion c) {
        return ConfiguracionResponse.builder()
                .id(c.getId())
                .clave(c.getClave())
                .valor(c.getValor())
                .descripcion(c.getDescripcion())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    public static Configuracion toEntity(ConfiguracionRequest r) {
        return Configuracion.builder()
                .clave(r.getClave())
                .valor(r.getValor())
                .descripcion(r.getDescripcion())
                .build();
    }
}
