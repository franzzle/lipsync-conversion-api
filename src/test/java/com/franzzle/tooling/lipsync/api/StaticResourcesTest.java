package com.franzzle.tooling.lipsync.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
class StaticResourcesTest {

    @Test
    @DisplayName("Root serves the copied HTML frontend")
    void rootServesHtml() {
        given()
                .when().get("/")
                .then()
                .statusCode(200)
                .contentType(containsString("text/html"))
                .body(containsString("Lipsync App"));
    }
}
