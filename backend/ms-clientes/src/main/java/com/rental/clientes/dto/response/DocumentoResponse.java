package com.rental.clientes.dto.response;

import com.rental.clientes.domain.enums.TipoDocumento;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentoResponse {
    private UUID id;
    private UUID clienteId;
    private TipoDocumento tipoDoc;
    private String descripcion;
    private String archivoUrl;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
    private boolean verificado;
    private OffsetDateTime createdAt;
}
