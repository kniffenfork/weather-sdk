package com.example;

import com.github.tomakehurst.wiremock.client.WireMock;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;

public class WiremockStubs {
    public static StubMapping stubGeocodingApiResponse() {
        return stubFor(
                get(urlPathEqualTo("/geo/1.0/direct"))
                        .withQueryParam("q", WireMock.equalTo("mos"))
                        .withQueryParam("limit", WireMock.equalTo("1"))
                        .withQueryParam("appid", WireMock.equalTo("API_KEY"))
                .willReturn(
                        aResponse()
                                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON)
                                .withHeader(HttpHeaders.ACCEPT_ENCODING, MediaType.APPLICATION_JSON)
                                .withStatus(200)
                                .withBodyFile("geocoding-api/geocoding-api-response.json")
                )
        );
    }

    public static StubMapping stubGeocodingEmptyResponse() {
        return stubFor(
                get(urlPathEqualTo("/geo/1.0/direct"))
                        .withQueryParam("limit", WireMock.equalTo("1"))
                        .withQueryParam("appid", WireMock.equalTo("API_KEY"))
                .willReturn(
                        aResponse()
                                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON)
                                .withHeader(HttpHeaders.ACCEPT_ENCODING, MediaType.APPLICATION_JSON)
                                .withBody("[]")
                ));
    }

    public static StubMapping stubGeocoding500Response() {
        return stubFor(
                get(urlPathEqualTo("/geo/1.0/direct"))
                        .withQueryParam("limit", WireMock.equalTo("1"))
                        .withQueryParam("appid", WireMock.equalTo("API_KEY"))
                .willReturn(
                        aResponse()
                                .withStatus(500)
                ));
    }

    public static StubMapping stubOpenweatherApiResponse() {
        return stubFor(
                get(urlPathEqualTo("/data/3.0/onecall"))
                        .withQueryParam("lat", equalTo("55.7504461"))
                        .withQueryParam("lon", equalTo("37.6174943"))
                        .withQueryParam("appid", equalTo("API_KEY"))
                .willReturn(
                        aResponse()
                                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON)
                                .withHeader(HttpHeaders.ACCEPT_ENCODING, MediaType.APPLICATION_JSON)
                                .withStatus(200)
                                .withBodyFile("openweather-api/openweather-api-response.json")
                )
        );
    }
}
