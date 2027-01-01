package si.unilj.fri.prpo.narocila.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class ZdravjeTest {

    @Test
    void liveVrneUp() {
        given()
                .when().get("/q/health/live")
                .then().statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void readyVrneUpInPreverjaBazo() {
        given()
                .when().get("/q/health/ready")
                .then().statusCode(200)
                .body("status", equalTo("UP"))
                .body("checks.name", hasItem("Database connections health check"));
    }

    @Test
    void startedVrneUp() {
        given()
                .when().get("/q/health/started")
                .then().statusCode(200)
                .body("status", equalTo("UP"));
    }
}
