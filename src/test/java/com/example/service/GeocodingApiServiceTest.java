package com.example.service;

import com.example.client.GeocodingApiClient;
import com.example.client.dto.CoordinatesResponse;
import static com.example.service.ConfigKeys.OPENWEATHER_API_KEY_PATH;
import com.example.service.exception.CoordinatesNotFoundException;
import com.example.service.exception.GeocodingApiException;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

@QuarkusTest
public class GeocodingApiServiceTest {
    @InjectMock
    @RestClient
    GeocodingApiClient geocodingApiClient;

    @Inject
    GeocodingApiService geocodingApiService;

    @ConfigProperty(name = OPENWEATHER_API_KEY_PATH)
    String openWeatherApiKey;

    @Test
    void shouldGetFirstMatchingCoordinates() {
        CoordinatesResponse coordinatesResponse = new CoordinatesResponse(
                "Moscow",
                55.7504461,
                37.6174943
        );
        Mockito.when(
                geocodingApiClient
                        .getCoordinates("Moscow", 1, openWeatherApiKey)
        ).thenReturn(Collections.singletonList(coordinatesResponse));
        CoordinatesResponse result = geocodingApiService.getFirstMatchingCoordinates("Moscow");
        Mockito.verify(geocodingApiClient).getCoordinates("Moscow", 1, openWeatherApiKey);
        assertEquals(coordinatesResponse, result);
    }

    @Test
    void shouldThrowSpecificExceptionOnNoMatchingCoordinates() {
        String invalidQuery = "abasc";
        Mockito.when(
                geocodingApiClient
                        .getCoordinates(invalidQuery, 1, openWeatherApiKey)
        ).thenReturn(Collections.emptyList());
        assertThrows(CoordinatesNotFoundException.class, () -> geocodingApiService.getFirstMatchingCoordinates(invalidQuery));
    }

    @Test
    void shouldThrowGenericExceptionOnAnyException() {
        Mockito.when(
                geocodingApiClient
                        .getCoordinates("Moscow", 1, openWeatherApiKey)
        ).thenThrow(new RuntimeException("Something went wrong"));
        assertThrows(GeocodingApiException.class, () -> geocodingApiService.getFirstMatchingCoordinates("Moscow"));
    }
}
