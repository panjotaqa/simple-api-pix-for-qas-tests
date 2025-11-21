package com.example.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

public class TestPixQrCodeCreate extends BaseTest {

    @Test
    public void testCreatePixQrCodeSuccess() {
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .body("{\n" +
                        "  \"amount\": 4000,\n" +
                        "  \"expiresIn\": 3600,\n" +
                        "  \"description\": \"Pagamento PIX com AbacatePay\"\n" +
                        "}")
                .when()
                .post("/pixQrCode/create")
                .then()
                .statusCode(200)
                .body("data.id", notNullValue())
                .body("data.amount", equalTo(4000))
                .body("data.status", equalTo("PENDING"))
                .body("data.brCode", notNullValue())
                .body("data.brCodeBase64", notNullValue())
                .body("error", nullValue());
    }

    @Test
    public void testCreatePixQrCodeWithCustomer() {
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .body("{\n" +
                        "  \"amount\": 5000,\n" +
                        "  \"expiresIn\": 3600,\n" +
                        "  \"description\": \"Pagamento PIX com AbacatePay\",\n" +
                        "  \"customer\": {\n" +
                        "    \"name\": \"João Silva\",\n" +
                        "    \"cellphone\": \"11999999999\",\n" +
                        "    \"email\": \"joao@example.com\",\n" +
                        "    \"taxId\": \"12345678900\"\n" +
                        "  }\n" +
                        "}")
                .when()
                .post("/pixQrCode/create")
                .then()
                .statusCode(200)
                .body("data.id", notNullValue())
                .body("data.amount", equalTo(5000))
                .body("data.status", equalTo("PENDING"))
                .body("error", nullValue());
    }

    @Test
    public void testCreatePixQrCodeWithoutAuth() {
        RestAssured.given()
                .spec(getRequestSpec())
                .body("{\n" +
                        "  \"amount\": 4000\n" +
                        "}")
                .when()
                .post("/pixQrCode/create")
                .then()
                .statusCode(401)
                .body("data", nullValue())
                .body("error", notNullValue());
    }

    @Test
    public void testCreatePixQrCodeInvalidAmount() {
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .body("{\n" +
                        "  \"amount\": 0\n" +
                        "}")
                .when()
                .post("/pixQrCode/create")
                .then()
                .statusCode(400)
                .body("data", nullValue())
                .body("error", notNullValue());
    }
}

