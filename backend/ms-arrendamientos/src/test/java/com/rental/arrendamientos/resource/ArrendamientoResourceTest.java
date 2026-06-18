package com.rental.arrendamientos.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.rental.arrendamientos.client.MsAuthClient;
import com.rental.arrendamientos.client.MsClientesClient;
import com.rental.arrendamientos.client.MsConfigClient;
import com.rental.arrendamientos.client.MsInmueblesClient;
import com.rental.arrendamientos.client.dto.ClienteRef;
import com.rental.arrendamientos.client.dto.ConfigRef;
import com.rental.arrendamientos.client.dto.InmuebleRef;
import com.rental.arrendamientos.client.dto.UsuarioRef;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.RestAssured;
import io.restassured.config.JsonConfig;
import io.restassured.path.json.config.JsonPathConfig.NumberReturnType;
import jakarta.ws.rs.core.MediaType;
import java.math.BigDecimal;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ArrendamientoResourceTest {

    private static final io.restassured.config.RestAssuredConfig BIG_DECIMAL_CFG = RestAssured.config()
            .jsonConfig(JsonConfig.jsonConfig().numberReturnType(NumberReturnType.BIG_DECIMAL));

    @InjectMock
    @RestClient
    MsAuthClient msAuthClient;

    @InjectMock
    @RestClient
    MsClientesClient msClientesClient;

    @InjectMock
    @RestClient
    MsInmueblesClient msInmueblesClient;

    @InjectMock
    @RestClient
    MsConfigClient msConfigClient;

    @BeforeEach
    void setup() {
        ClienteRef cli = new ClienteRef();
        cli.setId(UUID.randomUUID());
        cli.setListaNegra(false);
        cli.setEstado("activo");
        when(msClientesClient.obtener(any())).thenReturn(cli);

        InmuebleRef inm = new InmuebleRef();
        inm.setId(UUID.randomUUID());
        inm.setEstado("disponible");
        inm.setPrecioMes(new BigDecimal("2500"));
        inm.setDepositoGarantia(new BigDecimal("2500"));
        when(msInmueblesClient.obtener(any())).thenReturn(inm);
        when(msInmueblesClient.cambiarEstado(any(), any())).thenReturn(inm);

        UsuarioRef u = new UsuarioRef();
        u.setId(UUID.randomUUID());
        when(msAuthClient.me()).thenReturn(u);

        when(msConfigClient.obtener(anyString())).thenAnswer(inv -> {
            String clave = inv.getArgument(0);
            ConfigRef cfg = new ConfigRef();
            cfg.setClave(clave);
            cfg.setValor(switch (clave) {
                case "prefijo_contrato_i" -> "ARR";
                case "tasa_mora_diaria" -> "0.5";
                case "dias_gracia_mora" -> "3";
                default -> "";
            });
            return cfg;
        });
    }

    private String arrendamientoJson(LocalDateRange r) {
        return "{\"clienteId\":\"" + UUID.randomUUID() + "\",\"inmuebleId\":\"" + UUID.randomUUID()
                + "\",\"fechaInicio\":\"" + r.inicio + "\",\"fechaFin\":\"" + r.fin + "\",\"diaCobro\":5}";
    }

    private record LocalDateRange(String inicio, String fin) {
    }

    private static final LocalDateRange ANIO = new LocalDateRange("2026-07-01", "2026-12-01"); // 6 meses

    private String crear(LocalDateRange r) {
        return given().contentType(MediaType.APPLICATION_JSON).body(arrendamientoJson(r))
                .when().post("/api/v1/arrendamientos")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void crear_201_generaCuotas() {
        given().config(BIG_DECIMAL_CFG).contentType(MediaType.APPLICATION_JSON).body(arrendamientoJson(ANIO))
                .when().post("/api/v1/arrendamientos")
                .then().statusCode(201)
                .body("estado", is("activo"))
                .body("canonMensual", comparesEqualTo(new BigDecimal("2500.00")));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void crear_generaSeisCuotas() {
        String id = crear(ANIO);
        given().when().get("/api/v1/arrendamientos/" + id + "/cuotas")
                .then().statusCode(200).body("size()", is(6));
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/arrendamientos").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void crear_sinPermiso_403() {
        given().contentType(MediaType.APPLICATION_JSON).body(arrendamientoJson(ANIO))
                .when().post("/api/v1/arrendamientos").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void crear_clienteListaNegra_409() {
        ClienteRef cli = new ClienteRef();
        cli.setId(UUID.randomUUID());
        cli.setListaNegra(true);
        when(msClientesClient.obtener(any())).thenReturn(cli);
        given().contentType(MediaType.APPLICATION_JSON).body(arrendamientoJson(ANIO))
                .when().post("/api/v1/arrendamientos").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void crear_inmuebleNoDisponible_409() {
        InmuebleRef inm = new InmuebleRef();
        inm.setId(UUID.randomUUID());
        inm.setEstado("arrendado");
        inm.setPrecioMes(new BigDecimal("2500"));
        when(msInmueblesClient.obtener(any())).thenReturn(inm);
        given().contentType(MediaType.APPLICATION_JSON).body(arrendamientoJson(ANIO))
                .when().post("/api/v1/arrendamientos").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void cuota_pagarYDuplicado_409() {
        String id = crear(ANIO);
        String cuotaId = given().when().get("/api/v1/arrendamientos/" + id + "/cuotas")
                .then().statusCode(200).extract().path("[0].id");
        given().contentType(MediaType.APPLICATION_JSON).body("{}")
                .when().patch("/api/v1/arrendamientos/cuotas/" + cuotaId + "/pagar")
                .then().statusCode(200).body("estado", is("pagada"));
        given().contentType(MediaType.APPLICATION_JSON).body("{}")
                .when().patch("/api/v1/arrendamientos/cuotas/" + cuotaId + "/pagar").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void mora_cuotaVencida_enMora() {
        String id = crear(new LocalDateRange("2020-01-01", "2020-03-01")); // todas vencidas
        given().config(BIG_DECIMAL_CFG).when().get("/api/v1/arrendamientos/" + id + "/cuotas")
                .then().statusCode(200)
                .body("[0].estado", is("en_mora"))
                .body("[0].montoMora", greaterThan(new BigDecimal("0")));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void cargos_agregarYListar() {
        String id = crear(ANIO);
        given().contentType(MediaType.APPLICATION_JSON).body("{\"concepto\":\"Reparación\",\"monto\":150.0}")
                .when().post("/api/v1/arrendamientos/" + id + "/cargos").then().statusCode(201);
        given().when().get("/api/v1/arrendamientos/" + id + "/cargos")
                .then().statusCode(200).body("size()", is(1));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void contrato_generarYDuplicado_409() {
        String id = crear(ANIO);
        given().when().post("/api/v1/arrendamientos/" + id + "/contrato")
                .then().statusCode(201).body("nroContrato", is(org.hamcrest.Matchers.startsWith("ARR-")));
        given().when().post("/api/v1/arrendamientos/" + id + "/contrato").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void inspeccion_registrarYListar() {
        String id = crear(ANIO);
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"tipo\":\"entrada\",\"fecha\":\"2026-07-01\",\"condicionGeneral\":\"Buena\"}")
                .when().post("/api/v1/arrendamientos/" + id + "/inspecciones").then().statusCode(201);
        given().when().get("/api/v1/arrendamientos/" + id + "/inspecciones")
                .then().statusCode(200).body("size()", is(1));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void finalizar_200() {
        String id = crear(ANIO);
        given().contentType(MediaType.APPLICATION_JSON).body("{\"motivo\":\"Fin de contrato\"}")
                .when().post("/api/v1/arrendamientos/" + id + "/finalizar")
                .then().statusCode(200).body("estado", is("finalizado"));
    }
}
