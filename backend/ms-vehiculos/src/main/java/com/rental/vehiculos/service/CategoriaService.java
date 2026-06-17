package com.rental.vehiculos.service;

import com.rental.vehiculos.domain.entity.CategoriaVehiculo;
import com.rental.vehiculos.dto.request.CategoriaRequest;
import com.rental.vehiculos.dto.response.CategoriaResponse;
import com.rental.vehiculos.exception.BusinessException;
import com.rental.vehiculos.mapper.VehiculoMapper;
import com.rental.vehiculos.repository.CategoriaVehiculoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CategoriaService {

    @Inject
    CategoriaVehiculoRepository repository;

    @Transactional
    public List<CategoriaResponse> listar() {
        return repository.listarTodas().stream().map(VehiculoMapper::toCategoriaResponse).toList();
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        if (repository.existsByNombre(req.getNombre())) {
            throw new BusinessException("Ya existe una categoría con el nombre: " + req.getNombre(), 409);
        }
        CategoriaVehiculo c = VehiculoMapper.toCategoriaEntity(req);
        repository.persist(c);
        return VehiculoMapper.toCategoriaResponse(c);
    }

    @Transactional
    public CategoriaResponse actualizar(UUID id, CategoriaRequest req) {
        CategoriaVehiculo c = repository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Categoría no encontrada: " + id, 404));
        c.setNombre(req.getNombre());
        c.setDescripcion(req.getDescripcion());
        c.setPrecioDia(req.getPrecioDia());
        c.setPrecioSemana(req.getPrecioSemana());
        c.setPrecioMes(req.getPrecioMes());
        if (req.getDeposito() != null) {
            c.setDeposito(req.getDeposito());
        }
        if (req.getKmLibreDia() != null) {
            c.setKmLibreDia(req.getKmLibreDia());
        }
        if (req.getCostoKmExtra() != null) {
            c.setCostoKmExtra(req.getCostoKmExtra());
        }
        if (req.getPasajerosMax() != null) {
            c.setPasajerosMax(req.getPasajerosMax());
        }
        return VehiculoMapper.toCategoriaResponse(c);
    }

    public CategoriaVehiculo obtenerEntidad(UUID id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Categoría no encontrada: " + id, 404));
    }
}
