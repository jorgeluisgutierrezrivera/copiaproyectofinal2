package com.rental.pagos.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReciboResponse {
    private UUID id;
    private UUID pagoId;
    private String nroRecibo;
    private String pdfUrl;
    private UUID emitidoPor;
    private OffsetDateTime emitidoAt;
}
