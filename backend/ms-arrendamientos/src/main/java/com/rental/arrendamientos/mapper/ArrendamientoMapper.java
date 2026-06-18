package com.rental.arrendamientos.mapper;

import com.rental.arrendamientos.domain.entity.Arrendamiento;
import com.rental.arrendamientos.domain.entity.CargoAdicionalInmueble;
import com.rental.arrendamientos.domain.entity.ContratoArrendamiento;
import com.rental.arrendamientos.domain.entity.CuotaArrendamiento;
import com.rental.arrendamientos.domain.entity.InspeccionInmueble;
import com.rental.arrendamientos.dto.response.ArrendamientoDetalleResponse;
import com.rental.arrendamientos.dto.response.ArrendamientoResponse;
import com.rental.arrendamientos.dto.response.CargoResponse;
import com.rental.arrendamientos.dto.response.ContratoResponse;
import com.rental.arrendamientos.dto.response.CuotaResponse;
import com.rental.arrendamientos.dto.response.InspeccionResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class ArrendamientoMapper {

    private ArrendamientoMapper() {
    }

    /** Normaliza importes monetarios a 2 decimales para una representación JSON consistente. */
    private static BigDecimal money(BigDecimal v) {
        return v == null ? null : v.setScale(2, RoundingMode.HALF_UP);
    }

    public static ArrendamientoResponse toResponse(Arrendamiento a) {
        return ArrendamientoResponse.builder()
                .id(a.getId()).clienteId(a.getClienteId()).inmuebleId(a.getInmuebleId())
                .fechaInicio(a.getFechaInicio()).fechaFin(a.getFechaFin())
                .canonMensual(money(a.getCanonMensual())).estado(a.getEstado())
                .createdAt(a.getCreatedAt())
                .build();
    }

    public static ArrendamientoDetalleResponse toDetalle(Arrendamiento a) {
        return ArrendamientoDetalleResponse.builder()
                .id(a.getId()).clienteId(a.getClienteId()).inmuebleId(a.getInmuebleId())
                .usuarioId(a.getUsuarioId()).fechaInicio(a.getFechaInicio()).fechaFin(a.getFechaFin())
                .canonMensual(money(a.getCanonMensual())).depositoPagado(money(a.getDepositoPagado()))
                .diaCobro(a.getDiaCobro()).incrementoAnual(a.getIncrementoAnual()).estado(a.getEstado())
                .motivoFin(a.getMotivoFin()).observaciones(a.getObservaciones())
                .createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt())
                .build();
    }

    public static CuotaResponse toCuotaResponse(CuotaArrendamiento c) {
        return CuotaResponse.builder()
                .id(c.getId()).arrendamientoId(c.getArrendamientoId()).mes(c.getMes()).anio(c.getAnio())
                .fechaVencimiento(c.getFechaVencimiento()).monto(money(c.getMonto()))
                .montoMora(money(c.getMontoMora())).diasMora(c.getDiasMora()).estado(c.getEstado())
                .pagadaAt(c.getPagadaAt())
                .build();
    }

    public static CargoResponse toCargoResponse(CargoAdicionalInmueble c) {
        return CargoResponse.builder()
                .id(c.getId()).arrendamientoId(c.getArrendamientoId()).concepto(c.getConcepto())
                .monto(money(c.getMonto())).motivo(c.getMotivo()).createdAt(c.getCreatedAt())
                .build();
    }

    public static ContratoResponse toContratoResponse(ContratoArrendamiento c) {
        return ContratoResponse.builder()
                .id(c.getId()).arrendamientoId(c.getArrendamientoId()).nroContrato(c.getNroContrato())
                .firmadoCliente(c.isFirmadoCliente()).firmadoAgente(c.isFirmadoAgente())
                .createdAt(c.getCreatedAt())
                .build();
    }

    public static InspeccionResponse toInspeccionResponse(InspeccionInmueble i) {
        return InspeccionResponse.builder()
                .id(i.getId()).arrendamientoId(i.getArrendamientoId()).tipo(i.getTipo()).fecha(i.getFecha())
                .descripcion(i.getDescripcion()).condicionGeneral(i.getCondicionGeneral())
                .fotosUrl(i.getFotosUrl()).observaciones(i.getObservaciones())
                .realizadoPor(i.getRealizadoPor()).createdAt(i.getCreatedAt())
                .build();
    }
}
