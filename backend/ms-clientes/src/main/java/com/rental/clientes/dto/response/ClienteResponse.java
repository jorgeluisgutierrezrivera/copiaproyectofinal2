package com.rental.clientes.dto.response;

import com.rental.clientes.domain.enums.EstadoCliente;
import com.rental.clientes.domain.enums.TipoDocumento;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClienteResponse {
    private UUID id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String celular;
    private String nroDocumento;
    private TipoDocumento tipoDocumento;
    private String ciudad;
    private EstadoCliente estado;
    private boolean listaNegra;
    private OffsetDateTime createdAt;
}
