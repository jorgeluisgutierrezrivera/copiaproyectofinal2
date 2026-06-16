package com.rental.config.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ConfigResourceTest {

    @Test
    @TestSecurity(user = "lector", roles = {"supervisor"})
    void listar_devuelveLosSeeds() {
        given()
                .when().get("/api/v1/config")
                .then().statusCode(200)
                .body("totalElements", greaterThanOrEqualTo(9))
                .body("content.clave", hasItem("moneda"));
    }

    @Test
    @TestSecurity(user = "lector", roles = {"supervisor"})
    void obtener_existente_200() {
        given()
                .when().get("/api/v1/config/moneda")
                .then().statusCode(200)
                .body("clave", is("moneda"))
                .body("valor", is("BOB"));
    }

    @Test
    @TestSecurity(user = "lector", roles = {"supervisor"})
    void obtener_inexistente_404() {
        given()
                .when().get("/api/v1/config/no_existe")
                .then().statusCode(404)
                .body("status", is(404));
    }

    @Test
    void sinAutenticacion_401() {
        given()
                .when().get("/api/v1/config")
                .then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void crear_comoAdmin_201() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"clave\":\"test_param\",\"valor\":\"123\",\"descripcion\":\"demo\"}")
                .when().post("/api/v1/config")
                .then().statusCode(201)
                .body("clave", is("test_param"));
    }

    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void crear_claveInvalida_400() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"clave\":\"Clave Invalida\",\"valor\":\"x\"}")
                .when().post("/api/v1/config")
                .then().statusCode(400);
    }

    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void crear_claveDuplicada_409() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"clave\":\"moneda\",\"valor\":\"USD\"}")
                .when().post("/api/v1/config")
                .then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "admin", roles = {"admin"})
    void actualizar_comoAdmin_200() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"valor\":\"Test SA\"}")
                .when().put("/api/v1/config/nombre_empresa")
                .then().statusCode(200)
                .body("valor", is("Test SA"));
    }

    @Test
    @TestSecurity(user = "agente", roles = {"agente_cobranzas"})
    void escribir_sinPermiso_403() {
        given().contentType(MediaType.APPLICATION_JSON)
                .body("{\"valor\":\"9\"}")
                .when().put("/api/v1/config/nombre_empresa")
                .then().statusCode(403);
    }
}
