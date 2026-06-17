package com.rental.alquileres.mapper;

import com.rental.alquileres.domain.entity.AlquilerVehiculo;
import com.rental.alquileres.domain.entity.CargoAdicionalVehiculo;
import com.rental.alquileres.domain.entity.ContratoVehiculo;
import com.rental.alquileres.dto.response.AlquilerDetalleResponse;
import com.rental.alquileres.dto.response.AlquilerResponse;
import com.rental.alquileres.dto.response.CargoResponse;
import com.rental.alquileres.dto.response.ContratoResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class AlquilerMapper {

    private AlquilerMapper() {
    }

    /** Normaliza importes monetarios a 2 decimales para una representación JSON consistente. */
    private static BigDecimal money(BigDecimal v) {
        return v == null ? null : v.setScale(2, RoundingMode.HALF_UP);
    }

    public static AlquilerResponse toResponse(AlquilerVehiculo a) {
        return AlquilerResponse.builder()
                .id(a.getId()).clienteId(a.getClienteId()).vehiculoId(a.getVehiculoId())
                .fechaInicio(a.getFechaInicio()).fechaFinPrevista(a.getFechaFinPrevista())
                .estado(a.getEstado()).precioDia(money(a.getPrecioDia()))
                .totalEstimado(money(a.getTotalEstimado())).totalFinal(money(a.getTotalFinal()))
                .createdAt(a.getCreatedAt())
                .build();
    }

    public static AlquilerDetalleResponse toDetalle(AlquilerVehiculo a) {
        return AlquilerDetalleResponse.builder()
                .id(a.getId()).clienteId(a.getClienteId()).vehiculoId(a.getVehiculoId())
                .usuarioId(a.getUsuarioId()).fechaInicio(a.getFechaInicio())
                .fechaFinPrevista(a.getFechaFinPrevista()).fechaFinReal(a.getFechaFinReal())
                .precioDia(money(a.getPrecioDia())).depositoCobrado(money(a.getDepositoCobrado()))
                .totalEstimado(money(a.getTotalEstimado())).totalFinal(money(a.getTotalFinal()))
                .kmSalida(a.getKmSalida()).kmRetorno(a.getKmRetorno())
                .combustibleSalida(a.getCombustibleSalida()).combustibleRetorno(a.getCombustibleRetorno())
                .estado(a.getEstado()).lugarEntrega(a.getLugarEntrega())
                .lugarDevolucion(a.getLugarDevolucion()).observaciones(a.getObservaciones())
                .createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt())
                .build();
    }

    public static CargoResponse toCargoResponse(CargoAdicionalVehiculo c) {
        return CargoResponse.builder()
                .id(c.getId()).alquilerId(c.getAlquilerId()).concepto(c.getConcepto())
                .monto(money(c.getMonto())).motivo(c.getMotivo()).createdAt(c.getCreatedAt())
                .build();
    }

    public static ContratoResponse toContratoResponse(ContratoVehiculo c) {
        return ContratoResponse.builder()
                .id(c.getId()).alquilerId(c.getAlquilerId()).nroContrato(c.getNroContrato())
                .firmadoCliente(c.isFirmadoCliente()).firmadoAgente(c.isFirmadoAgente())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
