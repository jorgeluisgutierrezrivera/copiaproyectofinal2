package com.rental.auth.service;

import com.rental.auth.domain.entity.Rol;
import com.rental.auth.domain.entity.SesionUsuario;
import com.rental.auth.domain.entity.Usuario;
import com.rental.auth.dto.request.UsuarioRequest;
import com.rental.auth.dto.request.UsuarioUpdateRequest;
import com.rental.auth.dto.response.PageResponse;
import com.rental.auth.dto.response.UsuarioResponse;
import com.rental.auth.exception.BusinessException;
import com.rental.auth.mapper.AuthMapper;
import com.rental.auth.repository.RolRepository;
import com.rental.auth.repository.SesionUsuarioRepository;
import com.rental.auth.repository.UsuarioRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class UsuarioService {

    /** Precedencia para mapear el rol local desde los realm roles del JWT. */
    private static final List<String> PRECEDENCIA_ROLES = List.of(
            "super_admin", "admin", "agente_vehiculos", "agente_inmuebles", "agente_cobranzas", "supervisor");
    private static final String ROL_POR_DEFECTO = "supervisor";
    private static final int VENTANA_SESION_MIN = 30;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    RolRepository rolRepository;

    @Inject
    SesionUsuarioRepository sesionRepository;

    /** Resuelve el usuario local por keycloak_sub; si no existe, lo aprovisiona (JIT). */
    @Transactional
    public UsuarioResponse resolveOrProvision(IdentidadJwt identidad, String ip, String userAgent) {
        Usuario usuario = usuarioRepository.findByKeycloakSub(identidad.sub()).orElse(null);
        if (usuario == null) {
            usuario = aprovisionar(identidad);
        } else if (!usuario.isActivo()) {
            throw new BusinessException("Usuario inactivo", 403);
        }
        usuario.setUltimoAcceso(OffsetDateTime.now());
        registrarSesion(usuario, ip, userAgent);
        return AuthMapper.toResponse(usuario);
    }

    private Usuario aprovisionar(IdentidadJwt identidad) {
        Rol rol = rolRepository.findByNombre(mapearRol(identidad.realmRoles()))
                .or(() -> rolRepository.findByNombre(ROL_POR_DEFECTO))
                .orElseThrow(() -> new BusinessException("No hay roles configurados", 500));
        String nombre = identidad.givenName() != null ? identidad.givenName() : localPart(identidad.email());
        String apellido = identidad.familyName() != null ? identidad.familyName() : ".";
        Usuario usuario = Usuario.builder()
                .keycloakSub(identidad.sub())
                .email(identidad.email() != null ? identidad.email() : identidad.sub() + "@sin-email.local")
                .nombre(nombre)
                .apellido(apellido)
                .rol(rol)
                .activo(true)
                .build();
        usuarioRepository.persist(usuario);
        return usuario;
    }

    private void registrarSesion(Usuario usuario, String ip, String userAgent) {
        OffsetDateTime desde = OffsetDateTime.now().minusMinutes(VENTANA_SESION_MIN);
        if (sesionRepository.haySesionRecienteActiva(usuario.getId(), desde)) {
            return;
        }
        SesionUsuario sesion = SesionUsuario.builder()
                .usuario(usuario)
                .ipAddress(ip)
                .userAgent(userAgent)
                .activa(true)
                .build();
        sesionRepository.persist(sesion);
    }

    String mapearRol(java.util.Set<String> realmRoles) {
        if (realmRoles != null) {
            for (String r : PRECEDENCIA_ROLES) {
                if (realmRoles.contains(r)) {
                    return r;
                }
            }
        }
        return ROL_POR_DEFECTO;
    }

    private static String localPart(String email) {
        if (email == null || email.isBlank()) {
            return "Usuario";
        }
        int at = email.indexOf('@');
        return at > 0 ? email.substring(0, at) : email;
    }

    @Transactional
    public PageResponse<UsuarioResponse> listar(int page, int size) {
        var query = usuarioRepository.findAll(Sort.by("apellido").and("nombre"));
        long total = query.count();
        List<UsuarioResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(AuthMapper::toResponse)
                .toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public UsuarioResponse obtener(UUID id) {
        return AuthMapper.toResponse(obtenerEntidad(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        if (usuarioRepository.existsByKeycloakSub(req.getKeycloakSub())) {
            throw new BusinessException("El keycloak_sub ya existe", 409);
        }
        if (usuarioRepository.existsByEmail(req.getEmail())) {
            throw new BusinessException("El email ya existe: " + req.getEmail(), 409);
        }
        Rol rol = rolRepository.findByIdOptional(req.getRolId())
                .orElseThrow(() -> new BusinessException("Rol no encontrado: " + req.getRolId(), 404));
        Usuario usuario = Usuario.builder()
                .keycloakSub(req.getKeycloakSub())
                .nombre(req.getNombre())
                .apellido(req.getApellido())
                .email(req.getEmail())
                .telefono(req.getTelefono())
                .rol(rol)
                .activo(true)
                .build();
        usuarioRepository.persist(usuario);
        return AuthMapper.toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse actualizar(UUID id, UsuarioUpdateRequest req, boolean callerEsSuperAdmin) {
        Usuario usuario = obtenerEntidad(id);
        if (req.getNombre() != null) {
            usuario.setNombre(req.getNombre());
        }
        if (req.getApellido() != null) {
            usuario.setApellido(req.getApellido());
        }
        if (req.getTelefono() != null) {
            usuario.setTelefono(req.getTelefono());
        }
        if (req.getActivo() != null) {
            usuario.setActivo(req.getActivo());
        }
        if (req.getRolId() != null) {
            Rol rol = rolRepository.findByIdOptional(req.getRolId())
                    .orElseThrow(() -> new BusinessException("Rol no encontrado: " + req.getRolId(), 404));
            if ("super_admin".equals(rol.getNombre()) && !callerEsSuperAdmin) {
                throw new BusinessException("Solo un super_admin puede asignar el rol super_admin", 403);
            }
            usuario.setRol(rol);
        }
        return AuthMapper.toResponse(usuario);
    }

    private Usuario obtenerEntidad(UUID id) {
        return usuarioRepository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado: " + id, 404));
    }
}
