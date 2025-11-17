package com.example.service.exception;

public class CoordinatesNotFoundException extends RuntimeException {
    public CoordinatesNotFoundException() {
        super("Can't find coordinates for the given city");
    }
}
