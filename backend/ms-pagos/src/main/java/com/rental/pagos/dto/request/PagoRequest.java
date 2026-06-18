package com.rental.pagos.dto.request;

import com.rental.pagos.domain.enums.MetodoPago;
import com.rental.pagos.domain.enums.TipoOrigenPago;
import com.rental.pagos.domain.enums.TipoPago;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoRequest {

    @NotNull(message = "El cliente es requerido")
    private UUID clienteId;

    @NotNull(message = "El tipo de origen es requerido")
    private TipoOrigenPago tipoOrigen;

    @NotNull(message = "La referencia es requerida")
    private UUID referenciaId;

    @NotNull(message = "El tipo de pago es requerido")
    private TipoPago tipoPago;

    @NotNull(message = "El método de pago es requerido")
    private MetodoPago metodoPago;

    @NotNull(message = "El monto es requerido")
    @Positive(message = "El monto debe ser positivo")
    private BigDecimal monto;

    private String referenciaExterna;
    private String notas;
}
