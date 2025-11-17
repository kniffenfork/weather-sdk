package com.example.client.dto.weather;

import com.example.model.UnixTimestamp;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CurrentWeatherData(
        @JsonProperty("dt")
        UnixTimestamp datetime,
        UnixTimestamp sunrise,
        UnixTimestamp sunset,
        @JsonProperty("temp")
        Double temperature,
        @JsonProperty("feels_like")
        Double feelsLike,
        Integer visibility,
        @JsonProperty("wind_speed")
        Double windSpeed,
        @JsonProperty("weather")
        List<WeatherDescriptionData> weatherDescription
) {}
