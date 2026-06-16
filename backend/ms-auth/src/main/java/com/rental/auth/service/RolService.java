package com.rental.auth.service;

import com.rental.auth.domain.entity.Rol;
import com.rental.auth.dto.response.RolResponse;
import com.rental.auth.exception.BusinessException;
import com.rental.auth.mapper.AuthMapper;
import com.rental.auth.repository.RolRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class RolService {

    @Inject
    RolRepository rolRepository;

    @Transactional
    public List<RolResponse> listar() {
        return rolRepository.listAll(Sort.by("nombre")).stream()
                .map(AuthMapper::toRolResponse)
                .toList();
    }

    public Rol obtenerPorId(UUID id) {
        return rolRepository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Rol no encontrado: " + id, 404));
    }
}
