package com.rental.auth.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.jwt.Claim;
import io.quarkus.test.security.jwt.JwtSecurity;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UsuarioResourceTest {

    @Test
    @TestSecurity(user = "kc-jit-1", roles = {"super_admin"})
    @JwtSecurity(claims = {
            @Claim(key = "sub", value = "kc-jit-1"),
            @Claim(key = "email", value = "jit1@rental.com"),
            @Claim(key = "given_name", value = "Juan"),
            @Claim(key = "family_name", value = "Pérez"),
    })
    void me_aprovisionaUsuarioJIT() {
        given()
                .when().get("/api/v1/auth/usuarios/me")
                .then().statusCode(200)
                .body("email", is("jit1@rental.com"))
                .body("nombre", is("Juan"))
                .body("rol.nombre", is("super_admin"))
                .body("permisos", hasItem("configuracion:editar"));
    }

    @Test
    @TestSecurity(user = "kc-jit-2", roles = {"supervisor", "agente_vehiculos"})
    @JwtSecurity(claims = {
            @Claim(key = "sub", value = "kc-jit-2"),
            @Claim(key = "email", value = "jit2@rental.com"),
            @Claim(key = "given_name", value = "Ana"),
            @Claim(key = "family_name", value = "López"),
    })
    void me_mapeaRolPorPrecedencia() {
        // agente_vehiculos tiene mayor precedencia que supervisor
        given()
                .when().get("/api/v1/auth/usuarios/me")
                .then().statusCode(200)
                .body("rol.nombre", is("agente_vehiculos"))
                .body("permisos", hasItem("vehiculos:crear"));
    }

    @Test
    void me_sinAutenticacion_401() {
        given()
                .when().get("/api/v1/auth/usuarios/me")
                .then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "kc-admin", roles = {"admin"})
    @JwtSecurity(claims = {
            @Claim(key = "sub", value = "kc-admin"),
            @Claim(key = "email", value = "admin1@rental.com"),
    })
    void listar_comoAdmin_200() {
        // primero se auto-aprovisiona y luego lista
        given().when().get("/api/v1/auth/usuarios/me").then().statusCode(200);
        given()
                .when().get("/api/v1/auth/usuarios?page=0&size=20")
                .then().statusCode(200)
                .body("totalElements", greaterThanOrEqualTo(1));
    }

    @Test
    @TestSecurity(user = "kc-agente", roles = {"agente_cobranzas"})
    @JwtSecurity(claims = {@Claim(key = "sub", value = "kc-agente"), @Claim(key = "email", value = "ag@rental.com")})
    void listar_sinPermiso_403() {
        given()
                .when().get("/api/v1/auth/usuarios")
                .then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "kc-roles", roles = {"admin"})
    @JwtSecurity(claims = {@Claim(key = "sub", value = "kc-roles"), @Claim(key = "email", value = "roles@rental.com")})
    void roles_listar_200() {
        given()
                .when().get("/api/v1/auth/roles")
                .then().statusCode(200)
                .body("nombre", hasItem("super_admin"))
                .body("find { it.nombre == 'super_admin' }.permisos", notNullValue());
    }

    @Test
    @TestSecurity(user = "kc-super", roles = {"super_admin"})
    @JwtSecurity(claims = {@Claim(key = "sub", value = "kc-super"), @Claim(key = "email", value = "super@rental.com")})
    void crear_comoSuperAdmin_201_yDuplicado_409() {
        String rolId = given().when().get("/api/v1/auth/roles")
                .then().statusCode(200).extract().path("[0].id");

        String body = "{\"keycloakSub\":\"kc-nuevo\",\"nombre\":\"Nuevo\",\"apellido\":\"Usuario\","
                + "\"email\":\"nuevo@rental.com\",\"rolId\":\"" + rolId + "\"}";

        given().contentType(MediaType.APPLICATION_JSON).body(body)
                .when().post("/api/v1/auth/usuarios")
                .then().statusCode(201)
                .body("keycloakSub", is("kc-nuevo"));

        // mismo sub/email -> 409
        given().contentType(MediaType.APPLICATION_JSON).body(body)
                .when().post("/api/v1/auth/usuarios")
                .then().statusCode(409);
    }

    @Test
    @TestSecurity(user = "kc-admin2", roles = {"admin"})
    @JwtSecurity(claims = {@Claim(key = "sub", value = "kc-admin2"), @Claim(key = "email", value = "admin2@rental.com")})
    void crear_comoAdmin_403() {
        String body = "{\"keycloakSub\":\"x\",\"nombre\":\"X\",\"apellido\":\"Y\",\"email\":\"x@y.com\","
                + "\"rolId\":\"00000000-0000-0000-0000-000000000000\"}";
        given().contentType(MediaType.APPLICATION_JSON).body(body)
                .when().post("/api/v1/auth/usuarios")
                .then().statusCode(403);
    }
}
