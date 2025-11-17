package com.example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TemperatureData(
        @JsonProperty("temp")
        Double temperature,
        @JsonProperty("feels_like")
        Double feelsLike
) {}
