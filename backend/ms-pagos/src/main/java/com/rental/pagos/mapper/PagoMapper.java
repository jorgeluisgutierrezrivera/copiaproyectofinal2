package com.rental.pagos.mapper;

import com.rental.pagos.domain.entity.Pago;
import com.rental.pagos.domain.entity.Recibo;
import com.rental.pagos.dto.response.PagoDetalleResponse;
import com.rental.pagos.dto.response.PagoResponse;
import com.rental.pagos.dto.response.ReciboResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PagoMapper {

    private PagoMapper() {
    }

    private static BigDecimal money(BigDecimal v) {
        return v == null ? null : v.setScale(2, RoundingMode.HALF_UP);
    }

    public static PagoResponse toResponse(Pago p) {
        return PagoResponse.builder()
                .id(p.getId()).clienteId(p.getClienteId()).tipoOrigen(p.getTipoOrigen())
                .referenciaId(p.getReferenciaId()).tipoPago(p.getTipoPago()).metodoPago(p.getMetodoPago())
                .monto(money(p.getMonto())).estado(p.getEstado()).pagadoAt(p.getPagadoAt())
                .createdAt(p.getCreatedAt())
                .build();
    }

    public static PagoDetalleResponse toDetalle(Pago p) {
        return PagoDetalleResponse.builder()
                .id(p.getId()).clienteId(p.getClienteId()).tipoOrigen(p.getTipoOrigen())
                .referenciaId(p.getReferenciaId()).tipoPago(p.getTipoPago()).metodoPago(p.getMetodoPago())
                .monto(money(p.getMonto())).estado(p.getEstado()).referenciaExterna(p.getReferenciaExterna())
                .notas(p.getNotas()).registradoPor(p.getRegistradoPor()).pagadoAt(p.getPagadoAt())
                .createdAt(p.getCreatedAt())
                .build();
    }

    public static ReciboResponse toReciboResponse(Recibo r) {
        return ReciboResponse.builder()
                .id(r.getId()).pagoId(r.getPagoId()).nroRecibo(r.getNroRecibo()).pdfUrl(r.getPdfUrl())
                .emitidoPor(r.getEmitidoPor()).emitidoAt(r.getEmitidoAt())
                .build();
    }
}
