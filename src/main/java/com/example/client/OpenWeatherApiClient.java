package com.example.client;

import com.example.client.dto.weather.OpenWeatherApiResponse;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "openweather-api")
public interface OpenWeatherApiClient {
    @GET
    OpenWeatherApiResponse getWeather(
            @QueryParam("lat") Double latitude,
            @QueryParam("lon") Double longitude,
            @QueryParam("appid") String apiKey
    );
}
