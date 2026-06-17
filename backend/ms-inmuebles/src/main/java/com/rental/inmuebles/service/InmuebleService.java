package com.rental.inmuebles.service;

import com.rental.inmuebles.client.MsAuthClient;
import com.rental.inmuebles.client.UsuarioRef;
import com.rental.inmuebles.domain.entity.CaracteristicaInmueble;
import com.rental.inmuebles.domain.entity.ImagenInmueble;
import com.rental.inmuebles.domain.entity.Inmueble;
import com.rental.inmuebles.domain.entity.MantenimientoInmueble;
import com.rental.inmuebles.domain.enums.EstadoInmueble;
import com.rental.inmuebles.dto.request.CaracteristicaRequest;
import com.rental.inmuebles.dto.request.CierreMantenimientoRequest;
import com.rental.inmuebles.dto.request.ImagenRequest;
import com.rental.inmuebles.dto.request.InmuebleRequest;
import com.rental.inmuebles.dto.request.MantenimientoRequest;
import com.rental.inmuebles.dto.response.CaracteristicaResponse;
import com.rental.inmuebles.dto.response.ImagenResponse;
import com.rental.inmuebles.dto.response.InmuebleDetalleResponse;
import com.rental.inmuebles.dto.response.InmuebleResponse;
import com.rental.inmuebles.dto.response.MantenimientoResponse;
import com.rental.inmuebles.dto.response.PageResponse;
import com.rental.inmuebles.exception.BusinessException;
import com.rental.inmuebles.mapper.InmuebleMapper;
import com.rental.inmuebles.repository.CaracteristicaInmuebleRepository;
import com.rental.inmuebles.repository.ImagenInmuebleRepository;
import com.rental.inmuebles.repository.InmuebleRepository;
import com.rental.inmuebles.repository.MantenimientoInmuebleRepository;
import com.rental.inmuebles.repository.TipoInmuebleRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class InmuebleService {

    private static final Logger LOG = Logger.getLogger(InmuebleService.class);

    @Inject
    InmuebleRepository inmuebleRepository;

    @Inject
    TipoInmuebleRepository tipoRepository;

    @Inject
    ImagenInmuebleRepository imagenRepository;

    @Inject
    CaracteristicaInmuebleRepository caracteristicaRepository;

    @Inject
    MantenimientoInmuebleRepository mantenimientoRepository;

    @Inject
    @RestClient
    MsAuthClient msAuthClient;

    @Transactional
    public PageResponse<InmuebleResponse> listar(int page, int size, EstadoInmueble estado, UUID tipoId,
            String ciudad, String q) {
        var query = inmuebleRepository.buscar(estado, tipoId, ciudad, q);
        long total = query.count();
        List<InmuebleResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(InmuebleMapper::toResponse).toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public InmuebleDetalleResponse obtenerDetalle(UUID id) {
        return InmuebleMapper.toDetalle(obtenerEntidad(id));
    }

    @Transactional
    public InmuebleResponse crear(InmuebleRequest req) {
        if (tipoRepository.findByIdOptional(req.getTipoId()).isEmpty()) {
            throw new BusinessException("Tipo de inmueble no encontrado: " + req.getTipoId(), 404);
        }
        Inmueble i = InmuebleMapper.toEntity(req);
        i.setEstado(EstadoInmueble.disponible);
        i.setActivo(true);
        inmuebleRepository.persist(i);
        return InmuebleMapper.toResponse(i);
    }

    @Transactional
    public InmuebleResponse actualizar(UUID id, InmuebleRequest req) {
        Inmueble i = obtenerEntidad(id);
        if (tipoRepository.findByIdOptional(req.getTipoId()).isEmpty()) {
            throw new BusinessException("Tipo de inmueble no encontrado: " + req.getTipoId(), 404);
        }
        i.setTipoId(req.getTipoId());
        i.setNombre(req.getNombre());
        i.setDescripcion(req.getDescripcion());
        i.setDireccion(req.getDireccion());
        i.setCiudad(req.getCiudad());
        i.setDepartamento(req.getDepartamento());
        if (req.getPais() != null && !req.getPais().isBlank()) {
            i.setPais(req.getPais());
        }
        i.setLatitud(req.getLatitud());
        i.setLongitud(req.getLongitud());
        i.setAreaM2(req.getAreaM2());
        if (req.getHabitaciones() != null) {
            i.setHabitaciones(req.getHabitaciones());
        }
        if (req.getBanos() != null) {
            i.setBanos(req.getBanos());
        }
        if (req.getMediosBanos() != null) {
            i.setMediosBanos(req.getMediosBanos());
        }
        if (req.getParqueos() != null) {
            i.setParqueos(req.getParqueos());
        }
        if (req.getPisos() != null) {
            i.setPisos(req.getPisos());
        }
        if (req.getAmoblado() != null) {
            i.setAmoblado(req.getAmoblado());
        }
        i.setPrecioMes(req.getPrecioMes());
        if (req.getDepositoGarantia() != null) {
            i.setDepositoGarantia(req.getDepositoGarantia());
        }
        if (req.getMesesDeposito() != null) {
            i.setMesesDeposito(req.getMesesDeposito());
        }
        i.setImagenPrincipalUrl(req.getImagenPrincipalUrl());
        i.setNotasInternas(req.getNotasInternas());
        i.setPropietarioNombre(req.getPropietarioNombre());
        i.setPropietarioContacto(req.getPropietarioContacto());
        return InmuebleMapper.toResponse(i);
    }

    @Transactional
    public void darDeBaja(UUID id) {
        Inmueble i = obtenerEntidad(id);
        if (i.getEstado() == EstadoInmueble.arrendado) {
            throw new BusinessException("No se puede dar de baja un inmueble arrendado", 409);
        }
        i.setEstado(EstadoInmueble.baja);
        i.setActivo(false);
    }

    @Transactional
    public InmuebleResponse cambiarEstado(UUID id, EstadoInmueble nuevo) {
        Inmueble i = obtenerEntidad(id);
        if (nuevo == EstadoInmueble.baja) {
            throw new BusinessException("Use DELETE para dar de baja un inmueble", 400);
        }
        i.setEstado(nuevo);
        return InmuebleMapper.toResponse(i);
    }

    // ── Imágenes ─────────────────────────────────────────────
    @Transactional
    public List<ImagenResponse> listarImagenes(UUID inmuebleId) {
        obtenerEntidad(inmuebleId);
        return imagenRepository.listByInmueble(inmuebleId).stream()
                .map(InmuebleMapper::toImagenResponse).toList();
    }

    @Transactional
    public ImagenResponse agregarImagen(UUID inmuebleId, ImagenRequest req) {
        obtenerEntidad(inmuebleId);
        ImagenInmueble img = ImagenInmueble.builder()
                .inmuebleId(inmuebleId).url(req.getUrl()).descripcion(req.getDescripcion())
                .orden(req.getOrden() != null ? req.getOrden() : (short) 0)
                .build();
        imagenRepository.persist(img);
        return InmuebleMapper.toImagenResponse(img);
    }

    // ── Características ────────────────────────────────────────
    @Transactional
    public List<CaracteristicaResponse> listarCaracteristicas(UUID inmuebleId) {
        obtenerEntidad(inmuebleId);
        return caracteristicaRepository.listByInmueble(inmuebleId).stream()
                .map(InmuebleMapper::toCaracteristicaResponse).toList();
    }

    @Transactional
    public CaracteristicaResponse agregarCaracteristica(UUID inmuebleId, CaracteristicaRequest req) {
        obtenerEntidad(inmuebleId);
        CaracteristicaInmueble c = CaracteristicaInmueble.builder()
                .inmuebleId(inmuebleId).caracteristica(req.getCaracteristica())
                .build();
        caracteristicaRepository.persist(c);
        return InmuebleMapper.toCaracteristicaResponse(c);
    }

    @Transactional
    public void eliminarCaracteristica(UUID caracteristicaId) {
        CaracteristicaInmueble c = caracteristicaRepository.findByIdOptional(caracteristicaId)
                .orElseThrow(() -> new BusinessException("Característica no encontrada: " + caracteristicaId, 404));
        caracteristicaRepository.delete(c);
    }

    // ── Mantenimientos ───────────────────────────────────────
    @Transactional
    public List<MantenimientoResponse> listarMantenimientos(UUID inmuebleId) {
        obtenerEntidad(inmuebleId);
        return mantenimientoRepository.listByInmueble(inmuebleId).stream()
                .map(InmuebleMapper::toMantenimientoResponse).toList();
    }

    @Transactional
    public MantenimientoResponse abrirMantenimiento(UUID inmuebleId, MantenimientoRequest req) {
        Inmueble i = obtenerEntidad(inmuebleId);
        if (i.getEstado() == EstadoInmueble.arrendado) {
            throw new BusinessException("No se puede registrar mantenimiento de un inmueble arrendado", 409);
        }
        MantenimientoInmueble m = MantenimientoInmueble.builder()
                .inmuebleId(inmuebleId).descripcion(req.getDescripcion()).tipo(req.getTipo())
                .fechaSolicitud(req.getFechaSolicitud()).proveedor(req.getProveedor())
                .facturaUrl(req.getFacturaUrl()).registradoPor(usuarioActualId())
                .build();
        mantenimientoRepository.persist(m);
        if (i.getEstado() == EstadoInmueble.disponible) {
            i.setEstado(EstadoInmueble.en_mantenimiento);
        }
        return InmuebleMapper.toMantenimientoResponse(m);
    }

    @Transactional
    public MantenimientoResponse cerrarMantenimiento(UUID mantenimientoId, CierreMantenimientoRequest req) {
        MantenimientoInmueble m = mantenimientoRepository.findByIdOptional(mantenimientoId)
                .orElseThrow(() -> new BusinessException("Mantenimiento no encontrado: " + mantenimientoId, 404));
        m.setFechaEjecucion(req.getFechaEjecucion());
        if (req.getCosto() != null) {
            m.setCosto(req.getCosto());
        }
        Inmueble i = obtenerEntidad(m.getInmuebleId());
        if (i.getEstado() == EstadoInmueble.en_mantenimiento) {
            i.setEstado(EstadoInmueble.disponible);
        }
        return InmuebleMapper.toMantenimientoResponse(m);
    }

    private Inmueble obtenerEntidad(UUID id) {
        return inmuebleRepository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Inmueble no encontrado: " + id, 404));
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
