package com.rental.pagos.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.comparesEqualTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.rental.pagos.client.MsArrendamientosClient;
import com.rental.pagos.client.MsAuthClient;
import com.rental.pagos.client.MsClientesClient;
import com.rental.pagos.client.MsConfigClient;
import com.rental.pagos.client.dto.ClienteRef;
import com.rental.pagos.client.dto.ConfigRef;
import com.rental.pagos.client.dto.CuotaRef;
import com.rental.pagos.client.dto.UsuarioRef;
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
class PagoResourceTest {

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
    MsConfigClient msConfigClient;

    @InjectMock
    @RestClient
    MsArrendamientosClient msArrendamientosClient;

    @BeforeEach
    void setup() {
        ClienteRef cli = new ClienteRef();
        cli.setId(UUID.randomUUID());
        cli.setEstado("activo");
        when(msClientesClient.obtener(any())).thenReturn(cli);

        UsuarioRef u = new UsuarioRef();
        u.setId(UUID.randomUUID());
        when(msAuthClient.me()).thenReturn(u);

        ConfigRef cfg = new ConfigRef();
        cfg.setClave("prefijo_recibo");
        cfg.setValor("REC");
        when(msConfigClient.obtener(anyString())).thenReturn(cfg);

        when(msArrendamientosClient.pagarCuota(any())).thenReturn(new CuotaRef());
    }

    private String pagoJson(String tipoOrigen, String tipoPago, String monto) {
        return "{\"clienteId\":\"" + UUID.randomUUID() + "\",\"tipoOrigen\":\"" + tipoOrigen
                + "\",\"referenciaId\":\"" + UUID.randomUUID() + "\",\"tipoPago\":\"" + tipoPago
                + "\",\"metodoPago\":\"efectivo\",\"monto\":" + monto + "}";
    }

    private String crearPago() {
        return given().contentType(MediaType.APPLICATION_JSON).body(pagoJson("alquiler_vehiculo", "saldo", "1500"))
                .when().post("/api/v1/pagos")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void registrar_201_procesado() {
        given().config(BIG_DECIMAL_CFG).contentType(MediaType.APPLICATION_JSON)
                .body(pagoJson("alquiler_vehiculo", "saldo", "1500"))
                .when().post("/api/v1/pagos")
                .then().statusCode(201)
                .body("estado", is("procesado"))
                .body("monto", comparesEqualTo(new BigDecimal("1500.00")));
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/pagos").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void registrar_sinPermiso_403() {
        given().contentType(MediaType.APPLICATION_JSON).body(pagoJson("alquiler_vehiculo", "saldo", "1500"))
                .when().post("/api/v1/pagos").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void registrar_montoInvalido_400() {
        given().contentType(MediaType.APPLICATION_JSON).body(pagoJson("alquiler_vehiculo", "saldo", "-5"))
                .when().post("/api/v1/pagos").then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void registrar_clienteInexistente_404() {
        when(msClientesClient.obtener(any())).thenThrow(new RuntimeException("404"));
        given().contentType(MediaType.APPLICATION_JSON).body(pagoJson("alquiler_vehiculo", "saldo", "1500"))
                .when().post("/api/v1/pagos").then().statusCode(404);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void registrar_cuotaArrendamiento_marcaCuotaEnM07() {
        given().contentType(MediaType.APPLICATION_JSON).body(pagoJson("arrendamiento_inmueble", "cuota", "2500"))
                .when().post("/api/v1/pagos").then().statusCode(201);
        verify(msArrendamientosClient, atLeastOnce()).pagarCuota(any());
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void listar_200() {
        crearPago();
        given().when().get("/api/v1/pagos").then().statusCode(200).body("content.size()", is(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void anular_200_yDuplicado_409() {
        String id = crearPago();
        given().contentType(MediaType.APPLICATION_JSON).body("{\"motivo\":\"Error de caja\"}")
                .when().post("/api/v1/pagos/" + id + "/anular")
                .then().statusCode(200).body("estado", is("reembolsado"));
        given().contentType(MediaType.APPLICATION_JSON).body("{\"motivo\":\"otra vez\"}")
                .when().post("/api/v1/pagos/" + id + "/anular").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void recibo_generarYDuplicado_409() {
        String id = crearPago();
        given().when().post("/api/v1/pagos/" + id + "/recibo")
                .then().statusCode(201).body("nroRecibo", is(org.hamcrest.Matchers.startsWith("REC-")));
        given().when().post("/api/v1/pagos/" + id + "/recibo").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void recibo_pagoAnulado_409() {
        String id = crearPago();
        given().contentType(MediaType.APPLICATION_JSON).body("{}")
                .when().post("/api/v1/pagos/" + id + "/anular").then().statusCode(200);
        given().when().post("/api/v1/pagos/" + id + "/recibo").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void anular_conRecibo_409() {
        String id = crearPago();
        given().when().post("/api/v1/pagos/" + id + "/recibo").then().statusCode(201);
        given().contentType(MediaType.APPLICATION_JSON).body("{}")
                .when().post("/api/v1/pagos/" + id + "/anular").then().statusCode(409);
    }
}
