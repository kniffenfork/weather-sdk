package com.example.service;

import com.example.client.OpenWeatherApiClient;
import com.example.client.dto.weather.OpenWeatherApiResponse;
import static com.example.service.ConfigKeys.OPENWEATHER_API_KEY_PATH;
import com.example.service.exception.OpenweatherApiException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class OpenWeatherApiService {
    @RestClient
    OpenWeatherApiClient openWeatherApiClient;

    @ConfigProperty(name = OPENWEATHER_API_KEY_PATH)
    String openWeatherApiKey;

    @Inject
    Logger logger;

    public OpenWeatherApiResponse getWeather(Double latitude, Double longitude) {
        try {
            return openWeatherApiClient.getWeather(latitude, longitude, openWeatherApiKey);
        } catch (Exception e) {
            logger.error("Error occurred while calling OpenWeather API", e);
            throw new OpenweatherApiException();
        }
    }
}
