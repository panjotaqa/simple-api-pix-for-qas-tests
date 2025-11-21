package com.example.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

public class BaseTest {
    
    protected static final String BASE_URL = "http://localhost:3000";
    protected static String authToken;

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected RequestSpecification getRequestSpec() {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .build();
    }

    protected RequestSpecification getAuthenticatedRequestSpec() {
        if (authToken == null) {
            authToken = performLogin();
        }
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", authToken)
                .build();
    }

    private String performLogin() {
        String token = RestAssured.given()
                .spec(getRequestSpec())
                .body("{\"email\":\"admin@admin.com\",\"password\":\"admin\"}")
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("data.token");

        return token;
    }
}

