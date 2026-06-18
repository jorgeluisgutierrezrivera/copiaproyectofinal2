package com.rental.dashboard.dto;

import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardResumen {
    private long vehiculosTotal;
    private long vehiculosDisponibles;
    private long vehiculosEnAlquiler;
    private long inmueblesTotal;
    private long inmueblesDisponibles;
    private long inmueblesArrendados;
    private long alquileresActivos;
    private long arrendamientosActivos;
    private long clientesTotal;
    private long pagosProcesados;
    private OffsetDateTime generadoAt;
}
