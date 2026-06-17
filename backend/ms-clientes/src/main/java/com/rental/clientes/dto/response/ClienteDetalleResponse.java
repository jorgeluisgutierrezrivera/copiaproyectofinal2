package com.rental.clientes.dto.response;

import com.rental.clientes.domain.enums.EstadoCliente;
import com.rental.clientes.domain.enums.TipoDocumento;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClienteDetalleResponse {
    private UUID id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String celular;
    private String nroDocumento;
    private TipoDocumento tipoDocumento;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String ciudad;
    private String departamento;
    private String pais;
    private String referencia;
    private EstadoCliente estado;
    private boolean listaNegra;
    private String motivoListaNegra;
    private String notasInternas;
    private UUID creadoPor;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
