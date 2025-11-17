package com.example.controller;

import static com.example.WiremockStubs.stubGeocoding500Response;
import static com.example.WiremockStubs.stubGeocodingApiResponse;
import static com.example.WiremockStubs.stubGeocodingEmptyResponse;
import static com.example.WiremockStubs.stubOpenweatherApiResponse;
import com.example.dto.SysData;
import com.example.dto.TemperatureData;
import com.example.dto.WeatherData;
import com.example.dto.WeatherResponse;
import com.example.dto.WindData;
import com.example.model.UnixTimestamp;
import io.quarkiverse.wiremock.devservice.ConnectWireMock;
import io.quarkus.test.junit.QuarkusTest;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

@QuarkusTest
@ConnectWireMock
public class WeatherControllerTest {
    @Test
    void shouldRetrieveWeatherForProvidedCity() {
        stubGeocodingApiResponse();
        stubOpenweatherApiResponse();

        WeatherResponse response = given()
            .queryParam("city", "mos")
        .when()
            .get("/weather")
        .then().assertThat()
                .statusCode(200)
                .extract().body().as(WeatherResponse.class);

        WeatherResponse expectedResponse = new WeatherResponse(
                new WeatherData(
                        "Rain",
                        "moderate rain"
                ),
                new TemperatureData(
                        278.04,
                        273.87
                ),
                4467,
                new WindData(6.1),
                new UnixTimestamp(1763425272L),
                new SysData(
                        new UnixTimestamp(1763442658L),
                        new UnixTimestamp(1763471923L)
                ),
                10800,
                "Moscow"
        );
        assertEquals(expectedResponse, response);
    }

    @Test
    void shouldReturn400OnMissingCityParameter() {
        given()
            .queryParam("city", "")
        .when()
            .get("/weather")
        .then().assertThat()
                .statusCode(400);
    }

    @Test
    void shouldReturn404OnNoMatchingCoordinates() {
        stubGeocodingEmptyResponse();
        given()
            .queryParam("city", "abasc")
        .when()
            .get("/weather")
        .then().assertThat()
                .statusCode(404);
    }

    @Test
    void shouldReturn500OnGenericException() {
        stubGeocoding500Response();
        given()
            .queryParam("city", "abasc")
        .when()
            .get("/weather")
        .then().assertThat()
                .statusCode(500);
    }
}
