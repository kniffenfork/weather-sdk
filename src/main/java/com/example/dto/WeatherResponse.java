package com.example.dto;

import com.example.model.UnixTimestamp;

public record WeatherResponse(
        WeatherData weather,
        TemperatureData temperature,
        Integer visibility,
        WindData wind,
        UnixTimestamp datetime,
        SysData sys,
        Integer timezone,
        String name
) {}