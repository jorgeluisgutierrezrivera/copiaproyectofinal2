package com.rental.dashboard.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

import com.rental.dashboard.client.MsAlquileresClient;
import com.rental.dashboard.client.MsArrendamientosClient;
import com.rental.dashboard.client.MsClientesClient;
import com.rental.dashboard.client.MsInmueblesClient;
import com.rental.dashboard.client.MsPagosClient;
import com.rental.dashboard.client.MsVehiculosClient;
import com.rental.dashboard.client.dto.PageRef;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class DashboardResourceTest {

    @InjectMock
    @RestClient
    MsVehiculosClient vehiculos;

    @InjectMock
    @RestClient
    MsInmueblesClient inmuebles;

    @InjectMock
    @RestClient
    MsAlquileresClient alquileres;

    @InjectMock
    @RestClient
    MsArrendamientosClient arrendamientos;

    @InjectMock
    @RestClient
    MsClientesClient clientes;

    @InjectMock
    @RestClient
    MsPagosClient pagos;

    private static PageRef page(long total) {
        PageRef p = new PageRef();
        p.setTotalElements(total);
        return p;
    }

    @BeforeEach
    void setup() {
        when(vehiculos.listar(any(), anyInt())).thenReturn(page(7));
        when(inmuebles.listar(any(), anyInt())).thenReturn(page(4));
        when(alquileres.listar(any(), anyInt())).thenReturn(page(3));
        when(arrendamientos.listar(any(), anyInt())).thenReturn(page(2));
        when(clientes.listar(any(), anyInt())).thenReturn(page(9));
        when(pagos.listar(any(), anyInt())).thenReturn(page(6));
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void resumen_200_agregaKpis() {
        given().when().get("/api/v1/dashboard/resumen")
                .then().statusCode(200)
                .body("vehiculosDisponibles", is(7))
                .body("inmueblesArrendados", is(4))
                .body("alquileresActivos", is(3))
                .body("arrendamientosActivos", is(2))
                .body("clientesTotal", is(9))
                .body("pagosProcesados", is(6));
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/dashboard/resumen").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void resumen_sinRol_403() {
        given().when().get("/api/v1/dashboard/resumen").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void resumen_resiliente_servicioCaido() {
        when(pagos.listar(any(), anyInt())).thenThrow(new RuntimeException("pagos caído"));
        given().when().get("/api/v1/dashboard/resumen")
                .then().statusCode(200)
                .body("pagosProcesados", is(0))
                .body("clientesTotal", is(9));
    }
}
