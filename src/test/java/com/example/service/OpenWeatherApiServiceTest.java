package com.example.service;

import com.example.client.OpenWeatherApiClient;
import com.example.client.dto.CoordinatesResponse;
import com.example.client.dto.weather.CurrentWeatherData;
import com.example.client.dto.weather.OpenWeatherApiResponse;
import com.example.client.dto.weather.WeatherDescriptionData;
import com.example.dto.WeatherData;
import com.example.model.UnixTimestamp;
import static com.example.service.ConfigKeys.OPENWEATHER_API_KEY_PATH;
import com.example.service.exception.OpenweatherApiException;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

@QuarkusTest
public class OpenWeatherApiServiceTest {
    @InjectMock
    @RestClient
    OpenWeatherApiClient openWeatherApiClient;

    @Inject
    OpenWeatherApiService openWeatherApiService;

    @ConfigProperty(name = OPENWEATHER_API_KEY_PATH)
    String openWeatherApiKey;

    @Test
    void shouldGetWeatherForProvidedCoordinates() {
        OpenWeatherApiResponse expectedResponse = new OpenWeatherApiResponse(
                3600,
                new CurrentWeatherData(
                        new UnixTimestamp(1763425272L),
                        new UnixTimestamp(1763442658L),
                        new UnixTimestamp(1763471923L),
                        278.04,
                        273.87,
                        4467,
                        6.1,
                        Collections.singletonList(
                                new WeatherDescriptionData(
                                        "Rain",
                                        "moderate rain"
                                )
                        )
                )
        );
        Mockito.when(openWeatherApiClient.getWeather(55.7504461, 37.6172993, openWeatherApiKey)).thenReturn(expectedResponse);
        OpenWeatherApiResponse response = openWeatherApiService.getWeather(55.7504461, 37.6172993);
        Mockito.verify(openWeatherApiClient).getWeather(55.7504461, 37.6172993, openWeatherApiKey);
        assertEquals(expectedResponse, response);
    }

    @Test
    void onErrorFromWeatherApiShouldThrowGenericException() {
        Mockito.when(openWeatherApiClient.getWeather(55.7504461, 37.6172993, openWeatherApiKey)).thenThrow(new RuntimeException("Something went wrong"));
        assertThrows(OpenweatherApiException.class, () -> openWeatherApiService.getWeather(55.7504461, 37.6172993));
    }
}
