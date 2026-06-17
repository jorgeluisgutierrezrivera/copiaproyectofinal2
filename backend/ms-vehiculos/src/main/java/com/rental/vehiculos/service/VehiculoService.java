package com.rental.vehiculos.service;

import com.rental.vehiculos.client.MsAuthClient;
import com.rental.vehiculos.client.UsuarioRef;
import com.rental.vehiculos.domain.entity.ImagenVehiculo;
import com.rental.vehiculos.domain.entity.MantenimientoVehiculo;
import com.rental.vehiculos.domain.entity.Vehiculo;
import com.rental.vehiculos.domain.enums.EstadoVehiculo;
import com.rental.vehiculos.dto.request.CierreMantenimientoRequest;
import com.rental.vehiculos.dto.request.ImagenRequest;
import com.rental.vehiculos.dto.request.MantenimientoRequest;
import com.rental.vehiculos.dto.request.VehiculoRequest;
import com.rental.vehiculos.dto.response.ImagenResponse;
import com.rental.vehiculos.dto.response.MantenimientoResponse;
import com.rental.vehiculos.dto.response.PageResponse;
import com.rental.vehiculos.dto.response.VehiculoDetalleResponse;
import com.rental.vehiculos.dto.response.VehiculoResponse;
import com.rental.vehiculos.exception.BusinessException;
import com.rental.vehiculos.mapper.VehiculoMapper;
import com.rental.vehiculos.repository.CategoriaVehiculoRepository;
import com.rental.vehiculos.repository.ImagenVehiculoRepository;
import com.rental.vehiculos.repository.MantenimientoVehiculoRepository;
import com.rental.vehiculos.repository.VehiculoRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class VehiculoService {

    private static final Logger LOG = Logger.getLogger(VehiculoService.class);

    @Inject
    VehiculoRepository vehiculoRepository;

    @Inject
    CategoriaVehiculoRepository categoriaRepository;

    @Inject
    ImagenVehiculoRepository imagenRepository;

    @Inject
    MantenimientoVehiculoRepository mantenimientoRepository;

    @Inject
    @RestClient
    MsAuthClient msAuthClient;

    @Transactional
    public PageResponse<VehiculoResponse> listar(int page, int size, EstadoVehiculo estado, UUID categoriaId, String q) {
        var query = vehiculoRepository.buscar(estado, categoriaId, q);
        long total = query.count();
        List<VehiculoResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(VehiculoMapper::toResponse).toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public VehiculoDetalleResponse obtenerDetalle(UUID id) {
        return VehiculoMapper.toDetalle(obtenerEntidad(id));
    }

    @Transactional
    public VehiculoResponse crear(VehiculoRequest req) {
        if (categoriaRepository.findByIdOptional(req.getCategoriaId()).isEmpty()) {
            throw new BusinessException("Categoría no encontrada: " + req.getCategoriaId(), 404);
        }
        if (vehiculoRepository.existsByPlaca(req.getPlaca())) {
            throw new BusinessException("Ya existe un vehículo con la placa: " + req.getPlaca(), 409);
        }
        if (vehiculoRepository.existsByNroChasis(req.getNroChasis())) {
            throw new BusinessException("Ya existe un vehículo con el chasis: " + req.getNroChasis(), 409);
        }
        Vehiculo v = VehiculoMapper.toEntity(req);
        v.setEstado(EstadoVehiculo.disponible);
        v.setActivo(true);
        vehiculoRepository.persist(v);
        return VehiculoMapper.toResponse(v);
    }

    @Transactional
    public VehiculoResponse actualizar(UUID id, VehiculoRequest req) {
        Vehiculo v = obtenerEntidad(id);
        if (!v.getPlaca().equals(req.getPlaca()) && vehiculoRepository.existsByPlaca(req.getPlaca())) {
            throw new BusinessException("Ya existe un vehículo con la placa: " + req.getPlaca(), 409);
        }
        v.setCategoriaId(req.getCategoriaId());
        v.setMarca(req.getMarca());
        v.setModelo(req.getModelo());
        v.setAnio(req.getAnio());
        v.setPlaca(req.getPlaca());
        v.setColor(req.getColor());
        v.setNroChasis(req.getNroChasis());
        v.setNroMotor(req.getNroMotor());
        v.setTipoCombustible(req.getTipoCombustible());
        v.setCapacidadTanque(req.getCapacidadTanque());
        v.setImagenPrincipalUrl(req.getImagenPrincipalUrl());
        v.setUbicacionActual(req.getUbicacionActual());
        v.setNotas(req.getNotas());
        return VehiculoMapper.toResponse(v);
    }

    @Transactional
    public void darDeBaja(UUID id) {
        Vehiculo v = obtenerEntidad(id);
        if (v.getEstado() == EstadoVehiculo.en_alquiler) {
            throw new BusinessException("No se puede dar de baja un vehículo en alquiler", 409);
        }
        v.setEstado(EstadoVehiculo.baja);
        v.setActivo(false);
    }

    @Transactional
    public VehiculoResponse cambiarEstado(UUID id, EstadoVehiculo nuevo) {
        Vehiculo v = obtenerEntidad(id);
        if (nuevo == EstadoVehiculo.baja) {
            throw new BusinessException("Use DELETE para dar de baja un vehículo", 400);
        }
        v.setEstado(nuevo);
        return VehiculoMapper.toResponse(v);
    }

    @Transactional
    public VehiculoResponse cambiarKilometraje(UUID id, int kilometraje) {
        Vehiculo v = obtenerEntidad(id);
        if (kilometraje > v.getKilometrajeActual()) {
            v.setKilometrajeActual(kilometraje);
        }
        return VehiculoMapper.toResponse(v);
    }

    @Transactional
    public List<ImagenResponse> listarImagenes(UUID vehiculoId) {
        obtenerEntidad(vehiculoId);
        return imagenRepository.listByVehiculo(vehiculoId).stream()
                .map(VehiculoMapper::toImagenResponse).toList();
    }

    @Transactional
    public ImagenResponse agregarImagen(UUID vehiculoId, ImagenRequest req) {
        obtenerEntidad(vehiculoId);
        ImagenVehiculo img = ImagenVehiculo.builder()
                .vehiculoId(vehiculoId).url(req.getUrl()).descripcion(req.getDescripcion())
                .orden(req.getOrden() != null ? req.getOrden() : (short) 0)
                .build();
        imagenRepository.persist(img);
        return VehiculoMapper.toImagenResponse(img);
    }

    @Transactional
    public List<MantenimientoResponse> listarMantenimientos(UUID vehiculoId) {
        obtenerEntidad(vehiculoId);
        return mantenimientoRepository.listByVehiculo(vehiculoId).stream()
                .map(VehiculoMapper::toMantenimientoResponse).toList();
    }

    @Transactional
    public MantenimientoResponse abrirMantenimiento(UUID vehiculoId, MantenimientoRequest req) {
        Vehiculo v = obtenerEntidad(vehiculoId);
        if (v.getEstado() == EstadoVehiculo.en_alquiler) {
            throw new BusinessException("No se puede registrar mantenimiento de un vehículo en alquiler", 409);
        }
        MantenimientoVehiculo m = MantenimientoVehiculo.builder()
                .vehiculoId(vehiculoId).tipo(req.getTipo()).descripcion(req.getDescripcion())
                .taller(req.getTaller()).fechaEntrada(req.getFechaEntrada()).kmEntrada(req.getKmEntrada())
                .facturaUrl(req.getFacturaUrl()).registradoPor(usuarioActualId())
                .build();
        mantenimientoRepository.persist(m);
        if (v.getEstado() == EstadoVehiculo.disponible) {
            v.setEstado(EstadoVehiculo.en_mantenimiento);
        }
        return VehiculoMapper.toMantenimientoResponse(m);
    }

    @Transactional
    public MantenimientoResponse cerrarMantenimiento(UUID mantenimientoId, CierreMantenimientoRequest req) {
        MantenimientoVehiculo m = mantenimientoRepository.findByIdOptional(mantenimientoId)
                .orElseThrow(() -> new BusinessException("Mantenimiento no encontrado: " + mantenimientoId, 404));
        m.setFechaSalida(req.getFechaSalida());
        if (req.getCosto() != null) {
            m.setCosto(req.getCosto());
        }
        Vehiculo v = obtenerEntidad(m.getVehiculoId());
        if (v.getEstado() == EstadoVehiculo.en_mantenimiento) {
            v.setEstado(EstadoVehiculo.disponible);
        }
        return VehiculoMapper.toMantenimientoResponse(m);
    }

    private Vehiculo obtenerEntidad(UUID id) {
        return vehiculoRepository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Vehículo no encontrado: " + id, 404));
    }

    private UUID usuarioActualId() {
        try {
            UsuarioRef ref = msAuthClient.me();
            return ref != null ? ref.getId() : null;
        } catch (Exception e) {
            LOG.warnf("No se pudo resolver el usuario actual: %s", e.getMessage());
            return null;
        }
    }
}
