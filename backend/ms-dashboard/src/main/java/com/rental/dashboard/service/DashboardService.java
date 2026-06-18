package com.rental.dashboard.service;

import com.rental.dashboard.client.MsAlquileresClient;
import com.rental.dashboard.client.MsArrendamientosClient;
import com.rental.dashboard.client.MsClientesClient;
import com.rental.dashboard.client.MsInmueblesClient;
import com.rental.dashboard.client.MsPagosClient;
import com.rental.dashboard.client.MsVehiculosClient;
import com.rental.dashboard.client.dto.PageRef;
import com.rental.dashboard.dto.DashboardResumen;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.function.Supplier;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class DashboardService {

    private static final Logger LOG = Logger.getLogger(DashboardService.class);

    @Inject
    @RestClient
    MsVehiculosClient vehiculos;

    @Inject
    @RestClient
    MsInmueblesClient inmuebles;

    @Inject
    @RestClient
    MsAlquileresClient alquileres;

    @Inject
    @RestClient
    MsArrendamientosClient arrendamientos;

    @Inject
    @RestClient
    MsClientesClient clientes;

    @Inject
    @RestClient
    MsPagosClient pagos;

    public DashboardResumen resumen() {
        return DashboardResumen.builder()
                .vehiculosTotal(count(() -> vehiculos.listar(null, 1)))
                .vehiculosDisponibles(count(() -> vehiculos.listar("disponible", 1)))
                .vehiculosEnAlquiler(count(() -> vehiculos.listar("en_alquiler", 1)))
                .inmueblesTotal(count(() -> inmuebles.listar(null, 1)))
                .inmueblesDisponibles(count(() -> inmuebles.listar("disponible", 1)))
                .inmueblesArrendados(count(() -> inmuebles.listar("arrendado", 1)))
                .alquileresActivos(count(() -> alquileres.listar("activo", 1)))
                .arrendamientosActivos(count(() -> arrendamientos.listar("activo", 1)))
                .clientesTotal(count(() -> clientes.listar(null, 1)))
                .pagosProcesados(count(() -> pagos.listar("procesado", 1)))
                .generadoAt(OffsetDateTime.now())
                .build();
    }

    /** Best-effort: si el servicio falla, el KPI es 0 y el resto del resumen continúa. */
    private long count(Supplier<PageRef> call) {
        try {
            PageRef p = call.get();
            return p != null ? p.getTotalElements() : 0;
        } catch (Exception e) {
            LOG.warnf("KPI no disponible (servicio caído): %s", e.getMessage());
            return 0;
        }
    }
}
