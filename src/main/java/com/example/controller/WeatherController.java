package com.example.controller;

import com.example.dto.WeatherResponse;
import com.google.common.cache.LoadingCache;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/weather")
public class WeatherController {
    @Inject
    LoadingCache<String, WeatherResponse> weatherCache;

    @GET()
    @Produces(MediaType.APPLICATION_JSON)
    public WeatherResponse getWeather(@QueryParam("city") @NotBlank String city) {
        return weatherCache.getUnchecked(city);
    }
}
