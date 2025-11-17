package com.example.model;

import com.fasterxml.jackson.annotation.JsonValue;

public record UnixTimestamp(@JsonValue Long value) {}
