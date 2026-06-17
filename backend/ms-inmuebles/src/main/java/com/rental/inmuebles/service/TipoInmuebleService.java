package com.rental.inmuebles.service;

import com.rental.inmuebles.domain.entity.TipoInmueble;
import com.rental.inmuebles.dto.request.TipoRequest;
import com.rental.inmuebles.dto.response.TipoResponse;
import com.rental.inmuebles.exception.BusinessException;
import com.rental.inmuebles.mapper.InmuebleMapper;
import com.rental.inmuebles.repository.TipoInmuebleRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class TipoInmuebleService {

    @Inject
    TipoInmuebleRepository repository;

    @Transactional
    public List<TipoResponse> listar() {
        return repository.listarTodos().stream().map(InmuebleMapper::toTipoResponse).toList();
    }

    @Transactional
    public TipoResponse crear(TipoRequest req) {
        if (repository.existsByNombre(req.getNombre())) {
            throw new BusinessException("Ya existe un tipo con el nombre: " + req.getNombre(), 409);
        }
        TipoInmueble t = InmuebleMapper.toTipoEntity(req);
        repository.persist(t);
        return InmuebleMapper.toTipoResponse(t);
    }

    @Transactional
    public TipoResponse actualizar(UUID id, TipoRequest req) {
        TipoInmueble t = repository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Tipo no encontrado: " + id, 404));
        if (!t.getNombre().equals(req.getNombre()) && repository.existsByNombre(req.getNombre())) {
            throw new BusinessException("Ya existe un tipo con el nombre: " + req.getNombre(), 409);
        }
        t.setNombre(req.getNombre());
        t.setDescripcion(req.getDescripcion());
        return InmuebleMapper.toTipoResponse(t);
    }
}
