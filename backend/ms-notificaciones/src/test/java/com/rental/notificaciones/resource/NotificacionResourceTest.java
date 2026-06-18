package com.rental.notificaciones.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.rental.notificaciones.client.MsArrendamientosClient;
import com.rental.notificaciones.client.MsClientesClient;
import com.rental.notificaciones.client.MsConfigClient;
import com.rental.notificaciones.client.dto.ClienteRef;
import com.rental.notificaciones.client.dto.ConfigRef;
import com.rental.notificaciones.client.dto.CuotaRef;
import io.quarkus.test.InjectMock;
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
class NotificacionResourceTest {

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
        cli.setNombre("Ana");
        cli.setApellido("Pérez");
        when(msClientesClient.obtener(any())).thenReturn(cli);

        ConfigRef cfg = new ConfigRef();
        cfg.setClave("nombre_empresa");
        cfg.setValor("Rental S.A.");
        when(msConfigClient.obtener(anyString())).thenReturn(cfg);
    }

    private String notifJson(String canal, String mensaje) {
        return "{\"clienteId\":\"" + UUID.randomUUID() + "\",\"canal\":\"" + canal
                + "\",\"asunto\":\"Aviso\",\"mensaje\":\"" + mensaje + "\"}";
    }

    private String crear() {
        return given().contentType(MediaType.APPLICATION_JSON).body(notifJson("email", "Hola"))
                .when().post("/api/v1/notificaciones")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void registrar_201_pendiente() {
        given().contentType(MediaType.APPLICATION_JSON).body(notifJson("email", "Bienvenido"))
                .when().post("/api/v1/notificaciones")
                .then().statusCode(201).body("estado", is("pendiente")).body("intentos", is(0));
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/notificaciones").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void registrar_sinRol_403() {
        given().contentType(MediaType.APPLICATION_JSON).body(notifJson("email", "x"))
                .when().post("/api/v1/notificaciones").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void registrar_mensajeVacio_400() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"clienteId\":\"" + UUID.randomUUID() + "\",\"canal\":\"email\",\"mensaje\":\"\"}")
                .when().post("/api/v1/notificaciones").then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void registrar_clienteInexistente_404() {
        when(msClientesClient.obtener(any())).thenThrow(new RuntimeException("404"));
        given().contentType(MediaType.APPLICATION_JSON).body(notifJson("email", "x"))
                .when().post("/api/v1/notificaciones").then().statusCode(404);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void enviar_200_yReenviar_409() {
        String id = crear();
        given().when().post("/api/v1/notificaciones/" + id + "/enviar")
                .then().statusCode(200).body("estado", is("enviado")).body("intentos", is(1));
        given().when().post("/api/v1/notificaciones/" + id + "/enviar").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void reintentar_200() {
        String id = crear();
        given().when().post("/api/v1/notificaciones/" + id + "/reintentar")
                .then().statusCode(200).body("estado", is("enviado"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void listar_supervisor_200() {
        given().when().get("/api/v1/notificaciones").then().statusCode(200);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void recordatorios_creaPorCuotaPendienteOEnMora() {
        CuotaRef c1 = new CuotaRef();
        c1.setId(UUID.randomUUID());
        c1.setMes(1);
        c1.setAnio(2026);
        c1.setMonto(new BigDecimal("800"));
        c1.setEstado("pendiente");
        CuotaRef c2 = new CuotaRef();
        c2.setId(UUID.randomUUID());
        c2.setMes(2);
        c2.setAnio(2026);
        c2.setMonto(new BigDecimal("800"));
        c2.setEstado("en_mora");
        CuotaRef c3 = new CuotaRef();
        c3.setId(UUID.randomUUID());
        c3.setMes(3);
        c3.setAnio(2026);
        c3.setMonto(new BigDecimal("800"));
        c3.setEstado("pagada");
        when(msArrendamientosClient.listarCuotas(any())).thenReturn(List.of(c1, c2, c3));

        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"arrendamientoId\":\"" + UUID.randomUUID() + "\",\"clienteId\":\"" + UUID.randomUUID()
                        + "\",\"canal\":\"email\"}")
                .when().post("/api/v1/notificaciones/recordatorios-cuotas")
                .then().statusCode(201).body("size()", is(2));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_cobranzas"})
    void listar_filtroEstado() {
        crear();
        given().when().get("/api/v1/notificaciones?estado=pendiente")
                .then().statusCode(200).body("content.size()", is(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }
}
