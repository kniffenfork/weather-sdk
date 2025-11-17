package com.example.service;

import com.example.client.GeocodingApiClient;
import com.example.client.dto.CoordinatesResponse;
import static com.example.service.ConfigKeys.OPENWEATHER_API_KEY_PATH;
import com.example.service.exception.CoordinatesNotFoundException;
import com.example.service.exception.GeocodingApiException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.NoSuchElementException;

@ApplicationScoped
public class GeocodingApiService {
    @RestClient
    GeocodingApiClient geocodingApiClient;

    @ConfigProperty(name = OPENWEATHER_API_KEY_PATH)
    String openWeatherApiKey;

    @Inject
    Logger logger;

    public CoordinatesResponse getFirstMatchingCoordinates(String query) {
        try {
            return geocodingApiClient.getCoordinates(query, 1, openWeatherApiKey).getFirst();
        } catch (NoSuchElementException e) {
            throw new CoordinatesNotFoundException();
        } catch (Exception e) {
            logger.error("Error occurred while calling geocoding API", e);
            throw new GeocodingApiException();
        }
    }
}
