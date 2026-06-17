package com.rental.vehiculos.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

import com.rental.vehiculos.client.MsAuthClient;
import com.rental.vehiculos.client.UsuarioRef;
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
class VehiculoResourceTest {

    @InjectMock
    @RestClient
    MsAuthClient msAuthClient;

    @BeforeEach
    void setup() {
        UsuarioRef ref = new UsuarioRef();
        ref.setId(UUID.randomUUID());
        Mockito.when(msAuthClient.me()).thenReturn(ref);
    }

    private String primeraCategoriaId() {
        return given().when().get("/api/v1/vehiculos/categorias")
                .then().statusCode(200).extract().path("[0].id");
    }

    private String vehiculoJson(String placa) {
        return "{\"categoriaId\":\"" + primeraCategoriaId() + "\",\"marca\":\"Toyota\",\"modelo\":\"Corolla\","
                + "\"anio\":2022,\"placa\":\"" + placa + "\",\"tipoCombustible\":\"gasolina\"}";
    }

    private String crearVehiculo(String placa) {
        return given().contentType(MediaType.APPLICATION_JSON).body(vehiculoJson(placa))
                .when().post("/api/v1/vehiculos")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void categorias_seeds() {
        given().when().get("/api/v1/vehiculos/categorias")
                .then().statusCode(200).body("size()", is(6));
    }

    @Test
    void sinAutenticacion_401() {
        given().when().get("/api/v1/vehiculos").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void crear_201_yObtener() {
        String id = crearVehiculo("ABC-111");
        given().when().get("/api/v1/vehiculos/" + id)
                .then().statusCode(200).body("placa", is("ABC-111")).body("estado", is("disponible"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void crear_placaDuplicada_409() {
        crearVehiculo("ABC-222");
        given().contentType(MediaType.APPLICATION_JSON).body(vehiculoJson("ABC-222"))
                .when().post("/api/v1/vehiculos").then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void crear_invalido_400() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"marca\":\"X\",\"modelo\":\"Y\",\"placa\":\"P\"}")
                .when().post("/api/v1/vehiculos").then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void crear_sinPermiso_403() {
        given().contentType(MediaType.APPLICATION_JSON).body(vehiculoJson("ABC-403"))
                .when().post("/api/v1/vehiculos").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void cambiarEstado_200() {
        String id = crearVehiculo("ABC-333");
        given().contentType(MediaType.APPLICATION_JSON).body("{\"estado\":\"en_alquiler\"}")
                .when().patch("/api/v1/vehiculos/" + id + "/estado")
                .then().statusCode(200).body("estado", is("en_alquiler"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void mantenimiento_abreYCierraEstado() {
        String id = crearVehiculo("ABC-444");
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"tipo\":\"preventivo\",\"descripcion\":\"Cambio de aceite\",\"fechaEntrada\":\"2026-06-16\"}")
                .when().post("/api/v1/vehiculos/" + id + "/mantenimientos")
                .then().statusCode(201);
        // vehículo pasó a en_mantenimiento
        given().when().get("/api/v1/vehiculos/" + id)
                .then().statusCode(200).body("estado", is("en_mantenimiento"));

        String mantId = given().when().get("/api/v1/vehiculos/" + id + "/mantenimientos")
                .then().statusCode(200).extract().path("[0].id");
        given().contentType(MediaType.APPLICATION_JSON).body("{\"fechaSalida\":\"2026-06-17\",\"costo\":150.0}")
                .when().patch("/api/v1/vehiculos/mantenimientos/" + mantId + "/cerrar")
                .then().statusCode(200);
        // vuelve a disponible
        given().when().get("/api/v1/vehiculos/" + id)
                .then().statusCode(200).body("estado", is("disponible"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"admin"})
    void darDeBaja_204() {
        String id = crearVehiculo("ABC-555");
        given().when().delete("/api/v1/vehiculos/" + id).then().statusCode(204);
        given().when().get("/api/v1/vehiculos/" + id).then().statusCode(200).body("estado", is("baja"));
    }

    @Test
    @TestSecurity(user = "u", roles = {"agente_vehiculos"})
    void imagenes_crearYListar() {
        String id = crearVehiculo("ABC-666");
        given().contentType(MediaType.APPLICATION_JSON).body("{\"url\":\"http://minio/img.jpg\",\"orden\":1}")
                .when().post("/api/v1/vehiculos/" + id + "/imagenes").then().statusCode(201);
        given().when().get("/api/v1/vehiculos/" + id + "/imagenes")
                .then().statusCode(200).body("size()", is(1));
    }

    @Test
    @TestSecurity(user = "u", roles = {"supervisor"})
    void listar_conFiltroEstado_200() {
        given().when().get("/api/v1/vehiculos?estado=disponible&page=0&size=20")
                .then().statusCode(200).body("totalElements", greaterThanOrEqualTo(0));
    }
}
