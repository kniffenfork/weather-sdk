package com.example.client.dto.weather;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenWeatherApiResponse(
        @JsonProperty("timezone_offset")
        Integer timezoneOffset,
        CurrentWeatherData current
) {}
