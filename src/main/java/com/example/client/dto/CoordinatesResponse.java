package com.example.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CoordinatesResponse(
        String name,
        @JsonProperty("lat")
        Double latitude,
        @JsonProperty("lon")
        Double longitude
) {}
