package com.rental.alquileres.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.rental.alquileres.client.MsAuthClient;
import com.rental.alquileres.client.MsClientesClient;
import com.rental.alquileres.client.MsConfigClient;
import com.rental.alquileres.client.MsVehiculosClient;
import com.rental.alquileres.client.dto.CategoriaRef;
import com.rental.alquileres.client.dto.ClienteRef;
import com.rental.alquileres.client.dto.ConfigRef;
import com.rental.alquileres.client.dto.UsuarioRef;
import com.rental.alquileres.client.dto.VehiculoRef;
import io.quarkus.test.InjectMock;
import io.restassured.RestAssured;
import io.restassured.config.JsonConfig;
import io.restassured.path.json.config.JsonPathConfig.NumberReturnType;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.ws.rs.core.MediaType;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class AlquilerResourceTest {

    private static final UUID CAT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @InjectMock
    @RestClient
    MsAuthClient msAuthClient;

    @InjectMock
    @RestClient
    MsClientesClient msClientesClient;

    @InjectMock
    @RestClient
    MsVehiculosClient msVehiculosClient;

    @InjectMock
    @RestClient
    MsConfigClient msConfigClient;

    // JSON numbers parseados como BigDecimal -> comparesEqualTo ignora la escala (250 vs 250.00)
    private static final io.restassured.config.RestAssuredConfig BIG_DECIMAL_CFG = RestAssured.config()
            .jsonConfig(JsonConfig.jsonConfig().numberReturnType(NumberReturnType.BIG_DECIMAL));

    @BeforeEach
    void setup() {
        ClienteRef cli = new ClienteRef();
        cli.setId(UUID.randomUUID());
        cli.setListaNegra(false);
        cli.setEstado("activo");
        when(msClientesClient.obtener(any())).thenReturn(cli);

        VehiculoRef veh = new VehiculoRef();
        veh.setId(UUID.randomUUID());
        veh.setCategoriaId(CAT_ID);
        veh.setEstado("disponible");
        veh.setKilometrajeActual(1000);
        when(msVehiculosClient.obtener(any())).thenReturn(veh);
        when(msVehiculosClient.cambiarEstado(any(), any())).thenReturn(veh);
        when(msVehiculosClient.cambiarKilometraje(any(), any())).thenReturn(veh);

        CategoriaRef cat = new CategoriaRef();
        cat.setId(CAT_ID);
        cat.setPrecioDia(new BigDecimal("50"));
        cat.setDeposito(new BigDecimal("300"));
        cat.setKmLibreDia(100);
        cat.setCostoKmExtra(new BigDecimal("0.50"));
        when(msVehiculosClient.listarCategorias()).thenReturn(List.of(cat));

        UsuarioRef u = new UsuarioRef();
        u.setId(UUID.randomUUID());
        when(msAuthClient.me()).thenReturn(u);

        ConfigRef cfg = new ConfigRef();
        cfg.setClave("prefijo_contrato_v");
        cfg.setValor("ALQ");
        when(msConfigClient.obtener(anyString())).thenReturn(cfg);
    }

    private String reservaJson(UUID vehiculoId) {
        return "{\"clienteId\":\"" + UUID.randomUUID() + "\",\"vehiculoId\":\"" + vehiculoId
                + "\",\"fechaInicio\":\"2026-06-01\",\"fechaFinPrevista\":\"2026-06-06\"}";
    }

    private String crearReserva(UUID vehiculoId) {
        return given().contentType(MediaType.APPLICATION_JSON).body(reservaJson(vehiculoId))
                .when().post("/api/v1/alquileres-vehiculo")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void crear_201_calculaTotal() {
        given().config(BIG_DECIMAL_CFG).contentType(MediaType.APPLICATION_JSON).body(reservaJson(UUID.randomUUID()))
                .when().post("/api/v1/alquileres-vehiculo")
                .then().statusCode(201)
                .body("estado", is("reservado"))
                .body("totalEstimado", comparesEqualTo(new BigDecimal("250.00"))); // 50 * 5 días
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/alquileres-vehiculo").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void crear_sinPermiso_403() {
        given().contentType(MediaType.APPLICATION_JSON).body(reservaJson(UUID.randomUUID()))
                .when().post("/api/v1/alquileres-vehiculo").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void crear_clienteListaNegra_409() {
        ClienteRef cli = new ClienteRef();
        cli.setId(UUID.randomUUID());
        cli.setListaNegra(true);
        when(msClientesClient.obtener(any())).thenReturn(cli);
        given().contentType(MediaType.APPLICATION_JSON).body(reservaJson(UUID.randomUUID()))
                .when().post("/api/v1/alquileres-vehiculo").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void crear_vehiculoNoDisponible_409() {
        VehiculoRef veh = new VehiculoRef();
        veh.setId(UUID.randomUUID());
        veh.setCategoriaId(CAT_ID);
        veh.setEstado("en_mantenimiento");
        when(msVehiculosClient.obtener(any())).thenReturn(veh);
        given().contentType(MediaType.APPLICATION_JSON).body(reservaJson(UUID.randomUUID()))
                .when().post("/api/v1/alquileres-vehiculo").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void crear_solape_409() {
        UUID veh = UUID.randomUUID();
        crearReserva(veh);
        given().contentType(MediaType.APPLICATION_JSON).body(reservaJson(veh))
                .when().post("/api/v1/alquileres-vehiculo").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void cicloCompleto_entregarYCompletar_conCargoKm() {
        String id = crearReserva(UUID.randomUUID());
        given().contentType(MediaType.APPLICATION_JSON).body("{\"kmSalida\":1000,\"combustibleSalida\":1.0}")
                .when().post("/api/v1/alquileres-vehiculo/" + id + "/entregar")
                .then().statusCode(200).body("estado", is("activo"));
        // kmRetorno 2000 -> recorrido 1000 > kmLibre 500 (100*5) -> cargo (500 * 0.5 = 250)
        given().config(BIG_DECIMAL_CFG).contentType(MediaType.APPLICATION_JSON)
                .body("{\"kmRetorno\":2000,\"combustibleRetorno\":1.0,\"fechaFinReal\":\"2026-06-06\"}")
                .when().post("/api/v1/alquileres-vehiculo/" + id + "/completar")
                .then().statusCode(200)
                .body("estado", is("completado"))
                .body("totalFinal", comparesEqualTo(new BigDecimal("500.00"))); // 250 estimado + 250 cargo km

        given().when().get("/api/v1/alquileres-vehiculo/" + id + "/cargos")
                .then().statusCode(200).body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void entregar_transicionInvalida_409() {
        String id = crearReserva(UUID.randomUUID());
        given().contentType(MediaType.APPLICATION_JSON).body("{\"kmSalida\":1000}")
                .when().post("/api/v1/alquileres-vehiculo/" + id + "/entregar").then().statusCode(200);
        // entregar de nuevo (ya activo) -> 409
        given().contentType(MediaType.APPLICATION_JSON).body("{\"kmSalida\":1000}")
                .when().post("/api/v1/alquileres-vehiculo/" + id + "/entregar").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void cancelar_200() {
        String id = crearReserva(UUID.randomUUID());
        given().contentType(MediaType.APPLICATION_JSON).body("{\"motivo\":\"Cliente desistió\"}")
                .when().post("/api/v1/alquileres-vehiculo/" + id + "/cancelar")
                .then().statusCode(200).body("estado", is("cancelado"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void cargos_agregarYListar() {
        String id = crearReserva(UUID.randomUUID());
        given().contentType(MediaType.APPLICATION_JSON).body("{\"concepto\":\"Limpieza\",\"monto\":80.0}")
                .when().post("/api/v1/alquileres-vehiculo/" + id + "/cargos").then().statusCode(201);
        given().when().get("/api/v1/alquileres-vehiculo/" + id + "/cargos")
                .then().statusCode(200).body("size()", is(1));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void contrato_generarYDuplicado_409() {
        String id = crearReserva(UUID.randomUUID());
        given().when().post("/api/v1/alquileres-vehiculo/" + id + "/contrato")
                .then().statusCode(201).body("nroContrato", is(org.hamcrest.Matchers.startsWith("ALQ-")));
        given().when().post("/api/v1/alquileres-vehiculo/" + id + "/contrato").then().statusCode(409);
    }
}
