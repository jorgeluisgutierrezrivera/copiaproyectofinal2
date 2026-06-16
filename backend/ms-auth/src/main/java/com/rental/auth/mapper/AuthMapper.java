package com.rental.auth.mapper;

import com.rental.auth.domain.entity.Permiso;
import com.rental.auth.domain.entity.Rol;
import com.rental.auth.domain.entity.Usuario;
import com.rental.auth.dto.response.RolResponse;
import com.rental.auth.dto.response.RolResumen;
import com.rental.auth.dto.response.UsuarioResponse;
import java.util.List;

public final class AuthMapper {

    private AuthMapper() {
    }

    public static List<String> permisosDe(Rol rol) {
        return rol.getPermisos().stream()
                .map(Permiso::codigo)
                .sorted()
                .toList();
    }

    public static RolResumen toResumen(Rol rol) {
        return RolResumen.builder().id(rol.getId()).nombre(rol.getNombre()).build();
    }

    public static UsuarioResponse toResponse(Usuario u) {
        return UsuarioResponse.builder()
                .id(u.getId())
                .keycloakSub(u.getKeycloakSub())
                .nombre(u.getNombre())
                .apellido(u.getApellido())
                .email(u.getEmail())
                .telefono(u.getTelefono())
                .activo(u.isActivo())
                .rol(toResumen(u.getRol()))
                .permisos(permisosDe(u.getRol()))
                .ultimoAcceso(u.getUltimoAcceso())
                .build();
    }

    public static RolResponse toRolResponse(Rol rol) {
        return RolResponse.builder()
                .id(rol.getId())
                .nombre(rol.getNombre())
                .descripcion(rol.getDescripcion())
                .permisos(permisosDe(rol))
                .build();
    }
}
