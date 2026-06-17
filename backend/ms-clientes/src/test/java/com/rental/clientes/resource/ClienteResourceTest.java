package com.rental.clientes.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

import com.rental.clientes.client.MsAuthClient;
import com.rental.clientes.client.UsuarioRef;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.ws.rs.core.MediaType;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

@QuarkusTest
class ClienteResourceTest {

    @InjectMock
    @RestClient
    MsAuthClient msAuthClient;

    @BeforeEach
    void setup() {
        UsuarioRef ref = new UsuarioRef();
        ref.setId(UUID.randomUUID());
        ref.setNombre("Agente");
        Mockito.when(msAuthClient.me()).thenReturn(ref);
    }

    private String nuevoCliente(String doc) {
        return "{\"nombre\":\"Cli\",\"apellido\":\"Ente\",\"nroDocumento\":\"" + doc
                + "\",\"tipoDocumento\":\"ci\",\"ciudad\":\"La Paz\"}";
    }

    private String crearYObtenerId(String doc) {
        return given().contentType(MediaType.APPLICATION_JSON).body(nuevoCliente(doc))
                .when().post("/api/v1/clientes")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void listar_200() {
        given().when().get("/api/v1/clientes?page=0&size=20")
                .then().statusCode(200)
                .body("totalElements", greaterThanOrEqualTo(0));
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/clientes").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void crear_201_yObtener() {
        String id = crearYObtenerId("DOC-CREAR-1");
        given().when().get("/api/v1/clientes/" + id)
                .then().statusCode(200)
                .body("nroDocumento", is("DOC-CREAR-1"))
                .body("estado", is("activo"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void crear_duplicado_409() {
        crearYObtenerId("DOC-DUP-1");
        given().contentType(MediaType.APPLICATION_JSON).body(nuevoCliente("DOC-DUP-1"))
                .when().post("/api/v1/clientes")
                .then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void crear_invalido_400() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"apellido\":\"X\",\"nroDocumento\":\"D\",\"tipoDocumento\":\"ci\"}")
                .when().post("/api/v1/clientes")
                .then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void crear_sinPermiso_403() {
        given().contentType(MediaType.APPLICATION_JSON).body(nuevoCliente("DOC-403"))
                .when().post("/api/v1/clientes")
                .then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void obtener_inexistente_404() {
        given().when().get("/api/v1/clientes/" + UUID.randomUUID())
                .then().statusCode(404);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void listaNegra_ponerYQuitar_conHistorial() {
        String id = crearYObtenerId("DOC-LN-1");
        given().contentType(MediaType.APPLICATION_JSON).body("{\"enLista\":true,\"motivo\":\"Mora reiterada\"}")
                .when().patch("/api/v1/clientes/" + id + "/lista-negra")
                .then().statusCode(200)
                .body("estado", is("lista_negra"))
                .body("listaNegra", is(true));

        given().when().get("/api/v1/clientes/" + id + "/historial")
                .then().statusCode(200)
                .body("size()", greaterThanOrEqualTo(2)); // alta + lista negra

        given().contentType(MediaType.APPLICATION_JSON).body("{\"enLista\":false}")
                .when().patch("/api/v1/clientes/" + id + "/lista-negra")
                .then().statusCode(200)
                .body("estado", is("activo"))
                .body("listaNegra", is(false));
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void listaNegra_sinMotivo_400() {
        String id = crearYObtenerId("DOC-LN-2");
        given().contentType(MediaType.APPLICATION_JSON).body("{\"enLista\":true}")
                .when().patch("/api/v1/clientes/" + id + "/lista-negra")
                .then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void darDeBaja_204_estadoInactivo() {
        String id = crearYObtenerId("DOC-BAJA-1");
        given().when().delete("/api/v1/clientes/" + id).then().statusCode(204);
        given().when().get("/api/v1/clientes/" + id)
                .then().statusCode(200).body("estado", is("inactivo"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void documentos_crearYListar() {
        String id = crearYObtenerId("DOC-DOCS-1");
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"tipoDoc\":\"ci\",\"archivoUrl\":\"http://minio/doc.pdf\",\"descripcion\":\"CI\"}")
                .when().post("/api/v1/clientes/" + id + "/documentos")
                .then().statusCode(201);
        given().when().get("/api/v1/clientes/" + id + "/documentos")
                .then().statusCode(200).body("size()", is(1));
    }
}
