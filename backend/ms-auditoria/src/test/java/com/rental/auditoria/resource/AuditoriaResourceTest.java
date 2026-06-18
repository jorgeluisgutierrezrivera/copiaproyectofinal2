package com.rental.auditoria.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.rental.auditoria.client.MsAuthClient;
import com.rental.auditoria.client.dto.UsuarioRef;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.ws.rs.core.MediaType;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class AuditoriaResourceTest {

    @InjectMock
    @RestClient
    MsAuthClient msAuthClient;

    @BeforeEach
    void setup() {
        UsuarioRef u = new UsuarioRef();
        u.setId(UUID.randomUUID());
        when(msAuthClient.me()).thenReturn(u);
    }

    private String auditJson(String tabla, UUID registroId, String accion) {
        return "{\"tabla\":\"" + tabla + "\",\"registroId\":\"" + registroId + "\",\"accion\":\"" + accion
                + "\",\"datosNuevo\":{\"estado\":\"activo\"}}";
    }

    private String registrar(String tabla, UUID reg, String accion) {
        return given().contentType(MediaType.APPLICATION_JSON).body(auditJson(tabla, reg, accion))
                .when().post("/api/v1/auditoria")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void registrar_201() {
        given().contentType(MediaType.APPLICATION_JSON).body(auditJson("clientes", UUID.randomUUID(), "crear"))
                .when().post("/api/v1/auditoria")
                .then().statusCode(201).body("tabla", is("clientes")).body("accion", is("crear"));
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/auditoria").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void registrar_sinRol_403() {
        given().contentType(MediaType.APPLICATION_JSON).body(auditJson("clientes", UUID.randomUUID(), "crear"))
                .when().post("/api/v1/auditoria").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void registrar_sinTabla_400() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"registroId\":\"" + UUID.randomUUID() + "\",\"accion\":\"crear\"}")
                .when().post("/api/v1/auditoria").then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void jsonb_persisteYDevuelve() {
        String id = registrar("vehiculos", UUID.randomUUID(), "editar");
        given().when().get("/api/v1/auditoria/" + id)
                .then().statusCode(200).body("datosNuevo.estado", is("activo"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void listar_supervisor_200() {
        given().when().get("/api/v1/auditoria").then().statusCode(200);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void listar_filtroTabla() {
        registrar("pagos", UUID.randomUUID(), "crear");
        given().when().get("/api/v1/auditoria?tabla=pagos")
                .then().statusCode(200).body("content.size()", is(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void lineaDeTiempo_porRegistro() {
        UUID reg = UUID.randomUUID();
        registrar("arrendamientos", reg, "crear");
        registrar("arrendamientos", reg, "editar");
        given().when().get("/api/v1/auditoria/registro/arrendamientos/" + reg)
                .then().statusCode(200).body("size()", is(2));
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void detalle_404() {
        given().when().get("/api/v1/auditoria/" + UUID.randomUUID()).then().statusCode(404);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void detalle_200() {
        String id = registrar("inmuebles", UUID.randomUUID(), "crear");
        given().when().get("/api/v1/auditoria/" + id).then().statusCode(200).body("tabla", is("inmuebles"));
    }
}
