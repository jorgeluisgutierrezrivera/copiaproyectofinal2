package com.rental.clientes.service;

import com.rental.clientes.client.MsAuthClient;
import com.rental.clientes.client.UsuarioRef;
import com.rental.clientes.domain.entity.Cliente;
import com.rental.clientes.domain.entity.DocumentoCliente;
import com.rental.clientes.domain.entity.HistorialEstadoCliente;
import com.rental.clientes.domain.enums.EstadoCliente;
import com.rental.clientes.dto.request.ClienteRequest;
import com.rental.clientes.dto.request.DocumentoRequest;
import com.rental.clientes.dto.request.ListaNegraRequest;
import com.rental.clientes.dto.response.ClienteDetalleResponse;
import com.rental.clientes.dto.response.ClienteResponse;
import com.rental.clientes.dto.response.DocumentoResponse;
import com.rental.clientes.dto.response.HistorialResponse;
import com.rental.clientes.dto.response.PageResponse;
import com.rental.clientes.exception.BusinessException;
import com.rental.clientes.mapper.ClienteMapper;
import com.rental.clientes.repository.ClienteRepository;
import com.rental.clientes.repository.DocumentoClienteRepository;
import com.rental.clientes.repository.HistorialEstadoClienteRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class ClienteService {

    private static final Logger LOG = Logger.getLogger(ClienteService.class);

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    DocumentoClienteRepository documentoRepository;

    @Inject
    HistorialEstadoClienteRepository historialRepository;

    @Inject
    @RestClient
    MsAuthClient msAuthClient;

    @Transactional
    public PageResponse<ClienteResponse> listar(int page, int size, EstadoCliente estado, String q) {
        var query = clienteRepository.buscar(estado, q);
        long total = query.count();
        List<ClienteResponse> content = query.page(Page.of(page, size)).list().stream()
                .map(ClienteMapper::toResponse)
                .toList();
        return PageResponse.of(content, page, size, total);
    }

    @Transactional
    public ClienteDetalleResponse obtenerDetalle(UUID id) {
        return ClienteMapper.toDetalle(obtenerEntidad(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest req) {
        if (clienteRepository.existsByNroDocumento(req.getNroDocumento())) {
            throw new BusinessException("Ya existe un cliente con el documento: " + req.getNroDocumento(), 409);
        }
        if (clienteRepository.existsByEmail(req.getEmail())) {
            throw new BusinessException("Ya existe un cliente con el email: " + req.getEmail(), 409);
        }
        Cliente cliente = ClienteMapper.toEntity(req);
        cliente.setEstado(EstadoCliente.activo);
        cliente.setCreadoPor(usuarioActualId());
        clienteRepository.persist(cliente);
        registrarHistorial(cliente, null, EstadoCliente.activo, "Alta de cliente");
        return ClienteMapper.toResponse(cliente);
    }

    @Transactional
    public ClienteResponse actualizar(UUID id, ClienteRequest req) {
        Cliente c = obtenerEntidad(id);
        if (!c.getNroDocumento().equals(req.getNroDocumento())
                && clienteRepository.existsByNroDocumento(req.getNroDocumento())) {
            throw new BusinessException("Ya existe un cliente con el documento: " + req.getNroDocumento(), 409);
        }
        c.setNombre(req.getNombre());
        c.setApellido(req.getApellido());
        c.setEmail(req.getEmail());
        c.setTelefono(req.getTelefono());
        c.setCelular(req.getCelular());
        c.setNroDocumento(req.getNroDocumento());
        c.setTipoDocumento(req.getTipoDocumento());
        c.setFechaNacimiento(req.getFechaNacimiento());
        c.setDireccion(req.getDireccion());
        c.setCiudad(req.getCiudad());
        c.setDepartamento(req.getDepartamento());
        if (req.getPais() != null) {
            c.setPais(req.getPais());
        }
        c.setReferencia(req.getReferencia());
        c.setNotasInternas(req.getNotasInternas());
        return ClienteMapper.toResponse(c);
    }

    @Transactional
    public void darDeBaja(UUID id) {
        Cliente c = obtenerEntidad(id);
        if (c.getEstado() != EstadoCliente.inactivo) {
            EstadoCliente ant = c.getEstado();
            c.setEstado(EstadoCliente.inactivo);
            registrarHistorial(c, ant, EstadoCliente.inactivo, "Baja de cliente");
        }
    }

    @Transactional
    public ClienteResponse cambiarListaNegra(UUID id, ListaNegraRequest req) {
        Cliente c = obtenerEntidad(id);
        EstadoCliente ant = c.getEstado();
        if (req.isEnLista()) {
            if (req.getMotivo() == null || req.getMotivo().isBlank()) {
                throw new BusinessException("El motivo es requerido para poner en lista negra", 400);
            }
            c.setListaNegra(true);
            c.setMotivoListaNegra(req.getMotivo());
            c.setEstado(EstadoCliente.lista_negra);
            registrarHistorial(c, ant, EstadoCliente.lista_negra, req.getMotivo());
        } else {
            c.setListaNegra(false);
            c.setMotivoListaNegra(null);
            c.setEstado(EstadoCliente.activo);
            registrarHistorial(c, ant, EstadoCliente.activo, "Quitado de lista negra");
        }
        return ClienteMapper.toResponse(c);
    }

    @Transactional
    public List<DocumentoResponse> listarDocumentos(UUID clienteId) {
        obtenerEntidad(clienteId);
        return documentoRepository.listByCliente(clienteId).stream()
                .map(ClienteMapper::toDocumentoResponse)
                .toList();
    }

    @Transactional
    public DocumentoResponse agregarDocumento(UUID clienteId, DocumentoRequest req) {
        obtenerEntidad(clienteId);
        DocumentoCliente doc = DocumentoCliente.builder()
                .clienteId(clienteId)
                .tipoDoc(req.getTipoDoc())
                .descripcion(req.getDescripcion())
                .archivoUrl(req.getArchivoUrl())
                .fechaEmision(req.getFechaEmision())
                .fechaVencimiento(req.getFechaVencimiento())
                .verificado(false)
                .build();
        documentoRepository.persist(doc);
        return ClienteMapper.toDocumentoResponse(doc);
    }

    @Transactional
    public List<HistorialResponse> listarHistorial(UUID clienteId) {
        obtenerEntidad(clienteId);
        return historialRepository.listByCliente(clienteId).stream()
                .map(ClienteMapper::toHistorialResponse)
                .toList();
    }

    private void registrarHistorial(Cliente c, EstadoCliente ant, EstadoCliente nuevo, String motivo) {
        HistorialEstadoCliente h = HistorialEstadoCliente.builder()
                .clienteId(c.getId())
                .estadoAnt(ant)
                .estadoNuevo(nuevo)
                .motivo(motivo)
                .cambiadoPor(usuarioActualId())
                .build();
        historialRepository.persist(h);
    }

    private Cliente obtenerEntidad(UUID id) {
        return clienteRepository.findByIdOptional(id)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado: " + id, 404));
    }

    /** Resuelve el usuarios.id del agente autenticado vía ms-auth (token propagado). */
    private UUID usuarioActualId() {
        try {
            UsuarioRef ref = msAuthClient.me();
            return ref != null ? ref.getId() : null;
        } catch (Exception e) {
            LOG.warnf("No se pudo resolver el usuario actual desde ms-auth: %s", e.getMessage());
            return null;
        }
    }
}
