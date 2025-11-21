package com.example.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;

public class TestPixQrCodeSimulatePayment extends BaseTest {

    @Test
    public void testSimulatePaymentSuccess() {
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

        // Depois simula o pagamento
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .queryParam("id", qrCodeId)
                .body("{\n" +
                        "  \"metadata\": {}\n" +
                        "}")
                .when()
                .post("/pixQrCode/simulate-payment")
                .then()
                .statusCode(200)
                .body("data.id", equalTo(qrCodeId))
                .body("data.status", equalTo("PAID"))
                .body("error", nullValue());
    }

    @Test
    public void testSimulatePaymentWithoutAuth() {
        RestAssured.given()
                .spec(getRequestSpec())
                .queryParam("id", "pix_charabc123456789")
                .body("{\n" +
                        "  \"metadata\": {}\n" +
                        "}")
                .when()
                .post("/pixQrCode/simulate-payment")
                .then()
                .statusCode(401)
                .body("data", nullValue())
                .body("error", notNullValue());
    }

    @Test
    public void testSimulatePaymentNotFound() {
        RestAssured.given()
                .spec(getAuthenticatedRequestSpec())
                .queryParam("id", "00000000-0000-0000-0000-000000000000")
                .body("{\n" +
                        "  \"metadata\": {}\n" +
                        "}")
                .when()
                .post("/pixQrCode/simulate-payment")
                .then()
                .statusCode(404)
                .body("data", nullValue())
                .body("error", notNullValue());
    }
}

