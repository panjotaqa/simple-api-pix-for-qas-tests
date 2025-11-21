package com.example.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

public class TestAuthLogin extends BaseTest {

    @Test
    public void testLoginSuccess() {
        RestAssured.given()
                .spec(getRequestSpec())
                .body("{\"email\":\"admin@admin.com\",\"password\":\"admin\"}")
                .when()
                .post("/auth/login")
                .then().log().all()
                .statusCode(200)
                .body("data.token", notNullValue())
                .body("data.token", startsWith("Bearer"))
                .body("error", nullValue());
    }

    @Test
    public void testLoginInvalidCredentials() {
        RestAssured.given()
                .spec(getRequestSpec())
                .body("{\"email\":\"admin@admin.com\",\"password\":\"wrongpassword\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401)
                .body("data", nullValue())
                .body("error", notNullValue());
    }

    @Test
    public void testLoginMissingFields() {
        RestAssured.given()
                .spec(getRequestSpec())
                .body("{\"email\":\"admin@admin.com\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(400)
                .body("data", nullValue())
                .body("error", notNullValue());
    }
}

