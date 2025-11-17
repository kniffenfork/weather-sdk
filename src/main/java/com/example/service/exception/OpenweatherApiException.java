package com.example.service.exception;

public class OpenweatherApiException extends RuntimeException {
    public OpenweatherApiException() {
        super("Error occurred while calling Openweather API");
    }
}
