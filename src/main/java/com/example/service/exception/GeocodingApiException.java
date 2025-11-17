package com.example.service.exception;

public class GeocodingApiException extends RuntimeException {
    public GeocodingApiException() {
        super("Error occurred while calling geocoding API");
    }
}
