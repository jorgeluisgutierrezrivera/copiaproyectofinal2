package com.rental.pagos.dto.response;

import com.rental.pagos.domain.enums.EstadoPago;
import com.rental.pagos.domain.enums.MetodoPago;
import com.rental.pagos.domain.enums.TipoOrigenPago;
import com.rental.pagos.domain.enums.TipoPago;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PagoDetalleResponse {
    private UUID id;
    private UUID clienteId;
    private TipoOrigenPago tipoOrigen;
    private UUID referenciaId;
    private TipoPago tipoPago;
    private MetodoPago metodoPago;
    private BigDecimal monto;
    private EstadoPago estado;
    private String referenciaExterna;
    private String notas;
    private UUID registradoPor;
    private OffsetDateTime pagadoAt;
    private OffsetDateTime createdAt;
}
