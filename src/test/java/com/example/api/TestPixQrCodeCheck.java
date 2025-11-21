package com.example.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

public class TestPixQrCodeCheck extends BaseTest {

    @Test
    public void testCheckStatusSuccess() {
        // Primeiro cria um QRCode
        String qrCodeId = RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .body("{\n" +
                        "  \"amount\": 4000,\n" +
                        "  \"expiresIn\": 3600\n" +
                        "}")
                .when()
                .post("/pixQrCode/create")
                .then()
                .statusCode(200)
                .extract()
                .path("data.id");

        // Depois verifica o status
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .queryParam("id", qrCodeId)
                .when()
                .get("/pixQrCode/check")
                .then()
                .statusCode(200)
                .body("data.id", equalTo(qrCodeId))
                .body("data.status", equalTo("PENDING"))
                .body("data.amount", equalTo(4000))
                .body("error", nullValue());
    }

    @Test
    public void testCheckStatusAfterPayment() {
        // Primeiro cria um QRCode
        String qrCodeId = RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .body("{\n" +
                        "  \"amount\": 4000,\n" +
                        "  \"expiresIn\": 3600\n" +
                        "}")
                .when()
                .post("/pixQrCode/create")
                .then()
                .statusCode(200)
                .extract()
                .path("data.id");

        // Simula o pagamento
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .queryParam("id", qrCodeId)
                .body("{\"metadata\": {}}")
                .when()
                .post("/pixQrCode/simulate-payment")
                .then()
                .statusCode(200);

        // Verifica o status após pagamento
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .queryParam("id", qrCodeId)
                .when()
                .get("/pixQrCode/check")
                .then()
                .statusCode(200)
                .body("data.id", equalTo(qrCodeId))
                .body("data.status", equalTo("PAID"))
                .body("error", nullValue());
    }

    @Test
    public void testCheckStatusWithoutAuth() {
        RestAssured.given()
                .spec(getRequestSpec())
                .queryParam("id", "pix_charabc123456789")
                .when()
                .get("/pixQrCode/check")
                .then()
                .statusCode(401)
                .body("data", nullValue())
                .body("error", notNullValue());
    }

    @Test
    public void testCheckStatusNotFound() {
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .queryParam("id", "00000000-0000-0000-0000-000000000000")
                .when()
                .get("/pixQrCode/check")
                .then()
                .statusCode(404)
                .body("data", nullValue())
                .body("error", notNullValue());
    }
}

