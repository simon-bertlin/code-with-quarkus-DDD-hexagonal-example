package org.acme.players.framework.input;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class PlayerResourceTest {

    @Test
    void listsAllSeededPlayers() {
        given()
                .when().get("/players")
                .then()
                .statusCode(200)
                .body("type", hasItems("SOCCER", "BASKETBALL", "TENNIS", "GOLF"))
                .body("name", hasItems("Zlatan", "Jordan", "Djokovic", "Woods"));
    }

    @Test
    void summarizesSoccerPlayer() {
        given()
                .when().get("/players/1/summary")
                .then()
                .statusCode(200)
                .body(equalTo("Zlatan — soccer, FWD, 573 goals"));
    }

    @Test
    void summarizesBasketballPlayer() {
        given()
                .when().get("/players/2/summary")
                .then()
                .statusCode(200)
                .body(equalTo("Jordan — basketball, #23, 30.1 PPG"));
    }

    @Test
    void summarizesTennisPlayer() {
        given()
                .when().get("/players/3/summary")
                .then()
                .statusCode(200)
                .body(equalTo("Djokovic — tennis, ATP #1, 24 grand slams"));
    }

    @Test
    void summarizesGolfPlayer() {
        given()
                .when().get("/players/4/summary")
                .then()
                .statusCode(200)
                .body(equalTo("Woods — golf, handicap 0.0, 82 tournaments won"));
    }

    @Test
    void returns404ForUnknownPlayer() {
        given()
                .when().get("/players/unknown/summary")
                .then()
                .statusCode(404);
    }

    @Test
    void eligibleSoccerReturns200() {
        given()
                .when().get("/players/1/eligibility")
                .then()
                .statusCode(200)
                .body("status", equalTo("ELIGIBLE"))
                .body("playerId", equalTo("1"));
    }

    @Test
    void ineligibleSoccerReturns422WithSoccerCode() {
        given()
                .when().get("/players/5/eligibility")
                .then()
                .statusCode(422)
                .body("code", equalTo("SOCCER_NEVER_SCORED"))
                .body("playerId", equalTo("5"));
    }

    @Test
    void ineligibleBasketballReturns422WithBasketballCode() {
        given()
                .when().get("/players/6/eligibility")
                .then()
                .statusCode(422)
                .body("code", equalTo("BASKETBALL_BENCHED"))
                .body("playerId", equalTo("6"));
    }

    @Test
    void ineligibleTennisReturns422WithTennisCode() {
        given()
                .when().get("/players/7/eligibility")
                .then()
                .statusCode(422)
                .body("code", equalTo("TENNIS_RANKING_TOO_LOW"))
                .body("playerId", equalTo("7"));
    }

    @Test
    void ineligibleGolfReturns422WithGolfCode() {
        given()
                .when().get("/players/8/eligibility")
                .then()
                .statusCode(422)
                .body("code", equalTo("GOLF_HANDICAP_TOO_HIGH"))
                .body("playerId", equalTo("8"));
    }

    @Test
    void unknownPlayerEligibilityReturns404() {
        given()
                .when().get("/players/nope/eligibility")
                .then()
                .statusCode(404);
    }

    @Test
    void createsAndSummarizesPolymorphicTennisPlayer() {
        String body = """
                {
                  "type": "TENNIS",
                  "id": "99",
                  "name": "Federer",
                  "ranking": 2,
                  "grandSlams": 20
                }
                """;

        given().contentType("application/json").body(body)
                .when().post("/players")
                .then().statusCode(201);

        given()
                .when().get("/players/99/summary")
                .then()
                .statusCode(200)
                .body(equalTo("Federer — tennis, ATP #2, 20 grand slams"));
    }
}
