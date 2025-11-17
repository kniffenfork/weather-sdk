package com.example.service;

import com.example.dto.WeatherResponse;
import com.example.mapper.WeatherMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class WeatherService {
    @Inject
    GeocodingApiService geocodingApiService;

    @Inject
    OpenWeatherApiService openWeatherApiService;

    @Inject
    WeatherMapper weatherMapper;

    public WeatherResponse getWeather(String city) {
        var cityCoordinates = geocodingApiService.getFirstMatchingCoordinates(city);
        var openWeatherApiResponse = openWeatherApiService.getWeather(cityCoordinates.latitude(), cityCoordinates.longitude());
        return weatherMapper.from(openWeatherApiResponse, cityCoordinates.name());
    }
}
