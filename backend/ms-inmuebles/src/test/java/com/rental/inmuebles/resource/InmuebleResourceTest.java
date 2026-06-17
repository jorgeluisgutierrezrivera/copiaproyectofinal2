package com.rental.inmuebles.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

import com.rental.inmuebles.client.MsAuthClient;
import com.rental.inmuebles.client.UsuarioRef;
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
class InmuebleResourceTest {

    @InjectMock
    @RestClient
    MsAuthClient msAuthClient;

    @BeforeEach
    void setup() {
        UsuarioRef ref = new UsuarioRef();
        ref.setId(UUID.randomUUID());
        Mockito.when(msAuthClient.me()).thenReturn(ref);
    }

    private String primerTipoId() {
        return given().when().get("/api/v1/inmuebles/tipos")
                .then().statusCode(200).extract().path("[0].id");
    }

    private String inmuebleJson(String nombre) {
        return "{\"tipoId\":\"" + primerTipoId() + "\",\"nombre\":\"" + nombre + "\",\"direccion\":\"Av. Siempre Viva 123\","
                + "\"ciudad\":\"Santa Cruz\",\"habitaciones\":3,\"banos\":2,\"precioMes\":2500.00}";
    }

    private String crearInmueble(String nombre) {
        return given().contentType(MediaType.APPLICATION_JSON).body(inmuebleJson(nombre))
                .when().post("/api/v1/inmuebles")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void tipos_seeds() {
        given().when().get("/api/v1/inmuebles/tipos")
                .then().statusCode(200).body("size()", is(6));
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/inmuebles").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void crear_201_yObtener() {
        String id = crearInmueble("Casa Equipetrol");
        given().when().get("/api/v1/inmuebles/" + id)
                .then().statusCode(200).body("nombre", is("Casa Equipetrol")).body("estado", is("disponible"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void crear_invalido_400() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"nombre\":\"X\"}")
                .when().post("/api/v1/inmuebles").then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void crear_sinPermiso_403() {
        given().contentType(MediaType.APPLICATION_JSON).body(inmuebleJson("Casa 403"))
                .when().post("/api/v1/inmuebles").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void crearTipo_duplicado_409() {
        given().contentType(MediaType.APPLICATION_JSON).body("{\"nombre\":\"Casa\"}")
                .when().post("/api/v1/inmuebles/tipos").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void cambiarEstado_200() {
        String id = crearInmueble("Depto Centro");
        given().contentType(MediaType.APPLICATION_JSON).body("{\"estado\":\"arrendado\"}")
                .when().patch("/api/v1/inmuebles/" + id + "/estado")
                .then().statusCode(200).body("estado", is("arrendado"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void mantenimiento_abreYCierraEstado() {
        String id = crearInmueble("Casa Mant");
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"descripcion\":\"Pintura general\",\"fechaSolicitud\":\"2026-06-16\"}")
                .when().post("/api/v1/inmuebles/" + id + "/mantenimientos")
                .then().statusCode(201);
        given().when().get("/api/v1/inmuebles/" + id)
                .then().statusCode(200).body("estado", is("en_mantenimiento"));

        String mantId = given().when().get("/api/v1/inmuebles/" + id + "/mantenimientos")
                .then().statusCode(200).extract().path("[0].id");
        given().contentType(MediaType.APPLICATION_JSON).body("{\"fechaEjecucion\":\"2026-06-18\",\"costo\":900.0}")
                .when().patch("/api/v1/inmuebles/mantenimientos/" + mantId + "/cerrar")
                .then().statusCode(200);
        given().when().get("/api/v1/inmuebles/" + id)
                .then().statusCode(200).body("estado", is("disponible"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void darDeBaja_204() {
        String id = crearInmueble("Casa Baja");
        given().when().delete("/api/v1/inmuebles/" + id).then().statusCode(204);
        given().when().get("/api/v1/inmuebles/" + id).then().statusCode(200).body("estado", is("baja"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void imagenes_crearYListar() {
        String id = crearInmueble("Casa Fotos");
        given().contentType(MediaType.APPLICATION_JSON).body("{\"url\":\"http://minio/casa.jpg\",\"orden\":1}")
                .when().post("/api/v1/inmuebles/" + id + "/imagenes").then().statusCode(201);
        given().when().get("/api/v1/inmuebles/" + id + "/imagenes")
                .then().statusCode(200).body("size()", is(1));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_inmuebles"})
    void caracteristicas_crearListarYEliminar() {
        String id = crearInmueble("Casa Amenidades");
        String caracId = given().contentType(MediaType.APPLICATION_JSON).body("{\"caracteristica\":\"Piscina\"}")
                .when().post("/api/v1/inmuebles/" + id + "/caracteristicas")
                .then().statusCode(201).extract().path("id");
        given().when().get("/api/v1/inmuebles/" + id + "/caracteristicas")
                .then().statusCode(200).body("size()", is(1));
        given().when().delete("/api/v1/inmuebles/caracteristicas/" + caracId).then().statusCode(204);
        given().when().get("/api/v1/inmuebles/" + id + "/caracteristicas")
                .then().statusCode(200).body("size()", is(0));
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void listar_conFiltroEstado_200() {
        given().when().get("/api/v1/inmuebles?estado=disponible&page=0&size=20")
                .then().statusCode(200).body("totalElements", greaterThanOrEqualTo(0));
    }
}
