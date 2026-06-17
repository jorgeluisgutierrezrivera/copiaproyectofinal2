package com.rental.clientes.mapper;

import com.rental.clientes.domain.entity.Cliente;
import com.rental.clientes.domain.entity.DocumentoCliente;
import com.rental.clientes.domain.entity.HistorialEstadoCliente;
import com.rental.clientes.dto.request.ClienteRequest;
import com.rental.clientes.dto.response.ClienteDetalleResponse;
import com.rental.clientes.dto.response.ClienteResponse;
import com.rental.clientes.dto.response.DocumentoResponse;
import com.rental.clientes.dto.response.HistorialResponse;

public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static ClienteResponse toResponse(Cliente c) {
        return ClienteResponse.builder()
                .id(c.getId())
                .nombre(c.getNombre())
                .apellido(c.getApellido())
                .email(c.getEmail())
                .telefono(c.getTelefono())
                .celular(c.getCelular())
                .nroDocumento(c.getNroDocumento())
                .tipoDocumento(c.getTipoDocumento())
                .ciudad(c.getCiudad())
                .estado(c.getEstado())
                .listaNegra(c.isListaNegra())
                .createdAt(c.getCreatedAt())
                .build();
    }

    public static ClienteDetalleResponse toDetalle(Cliente c) {
        return ClienteDetalleResponse.builder()
                .id(c.getId())
                .nombre(c.getNombre())
                .apellido(c.getApellido())
                .email(c.getEmail())
                .telefono(c.getTelefono())
                .celular(c.getCelular())
                .nroDocumento(c.getNroDocumento())
                .tipoDocumento(c.getTipoDocumento())
                .fechaNacimiento(c.getFechaNacimiento())
                .direccion(c.getDireccion())
                .ciudad(c.getCiudad())
                .departamento(c.getDepartamento())
                .pais(c.getPais())
                .referencia(c.getReferencia())
                .estado(c.getEstado())
                .listaNegra(c.isListaNegra())
                .motivoListaNegra(c.getMotivoListaNegra())
                .notasInternas(c.getNotasInternas())
                .creadoPor(c.getCreadoPor())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    public static Cliente toEntity(ClienteRequest r) {
        return Cliente.builder()
                .nombre(r.getNombre())
                .apellido(r.getApellido())
                .email(r.getEmail())
                .telefono(r.getTelefono())
                .celular(r.getCelular())
                .nroDocumento(r.getNroDocumento())
                .tipoDocumento(r.getTipoDocumento())
                .fechaNacimiento(r.getFechaNacimiento())
                .direccion(r.getDireccion())
                .ciudad(r.getCiudad())
                .departamento(r.getDepartamento())
                .pais(r.getPais())
                .referencia(r.getReferencia())
                .notasInternas(r.getNotasInternas())
                .build();
    }

    public static DocumentoResponse toDocumentoResponse(DocumentoCliente d) {
        return DocumentoResponse.builder()
                .id(d.getId())
                .clienteId(d.getClienteId())
                .tipoDoc(d.getTipoDoc())
                .descripcion(d.getDescripcion())
                .archivoUrl(d.getArchivoUrl())
                .fechaEmision(d.getFechaEmision())
                .fechaVencimiento(d.getFechaVencimiento())
                .verificado(d.isVerificado())
                .createdAt(d.getCreatedAt())
                .build();
    }

    public static HistorialResponse toHistorialResponse(HistorialEstadoCliente h) {
        return HistorialResponse.builder()
                .id(h.getId())
                .estadoAnt(h.getEstadoAnt())
                .estadoNuevo(h.getEstadoNuevo())
                .motivo(h.getMotivo())
                .cambiadoPor(h.getCambiadoPor())
                .createdAt(h.getCreatedAt())
                .build();
    }
}
