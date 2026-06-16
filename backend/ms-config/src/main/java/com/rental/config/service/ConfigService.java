package com.rental.config.service;

import com.rental.config.domain.entity.Configuracion;
import com.rental.config.dto.request.ConfiguracionRequest;
import com.rental.config.dto.request.ConfiguracionUpdateRequest;
import com.rental.config.dto.response.ConfiguracionResponse;
import com.rental.config.dto.response.PageResponse;
import com.rental.config.exception.BusinessException;
import com.rental.config.mapper.ConfigMapper;
import com.rental.config.repository.ConfiguracionRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class ConfigService {

    @Inject
    ConfiguracionRepository repository;

    @Inject
    SecurityIdentity identity;

    public PageResponse<ConfiguracionResponse> listar(int page, int size) {
        var query = repository.findAll(Sort.by("clave"));
        long total = query.count();
        List<ConfiguracionResponse> content = query.page(Page.of(page, size)).list()
                .stream()
                .map(ConfigMapper::toResponse)
                .toList();
        return PageResponse.of(content, page, size, total);
    }

    public ConfiguracionResponse obtener(String clave) {
        return ConfigMapper.toResponse(obtenerEntidad(clave));
    }

    @Transactional
    public ConfiguracionResponse crear(ConfiguracionRequest req) {
        if (repository.existsByClave(req.getClave())) {
            throw new BusinessException("La clave ya existe: " + req.getClave(), 409);
        }
        Configuracion c = ConfigMapper.toEntity(req);
        c.setUpdatedBy(currentUser());
        repository.persist(c);
        return ConfigMapper.toResponse(c);
    }

    @Transactional
    public ConfiguracionResponse actualizar(String clave, ConfiguracionUpdateRequest req) {
        Configuracion c = obtenerEntidad(clave);
        c.setValor(req.getValor());
        if (req.getDescripcion() != null) {
            c.setDescripcion(req.getDescripcion());
        }
        c.setUpdatedBy(currentUser());
        return ConfigMapper.toResponse(c);
    }

    // ── Getters tipados (uso interno / futura exposición a otros servicios) ──

    public String getString(String clave) {
        return obtenerEntidad(clave).getValor();
    }

    public int getInt(String clave) {
        return Integer.parseInt(getString(clave).trim());
    }

    public BigDecimal getDecimal(String clave) {
        return new BigDecimal(getString(clave).trim());
    }

    public boolean getBoolean(String clave) {
        return Boolean.parseBoolean(getString(clave).trim());
    }

    private Configuracion obtenerEntidad(String clave) {
        return repository.findByClave(clave)
                .orElseThrow(() -> new BusinessException("Parámetro no encontrado: " + clave, 404));
    }

    private UUID currentUser() {
        try {
            if (identity.getPrincipal() instanceof JsonWebToken token && token.getSubject() != null) {
                return UUID.fromString(token.getSubject());
            }
        } catch (Exception ignored) {
            // sub no parseable como UUID: se deja sin asignar (se reconcilia con ms-auth)
        }
        return null;
    }
}
