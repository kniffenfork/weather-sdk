package com.example.mapper;

import com.example.client.dto.weather.OpenWeatherApiResponse;
import com.example.dto.WeatherResponse;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WeatherMapper {
    @Mapping(expression = "java(openWeatherApiResponse.current().weatherDescription().get(0).main())", target = "weather.main")
    @Mapping(expression = "java(openWeatherApiResponse.current().weatherDescription().get(0).description())", target = "weather.description")
    @Mapping(source = "current.temperature", target = "temperature.temperature")
    @Mapping(source = "current.feelsLike", target = "temperature.feelsLike")
    @Mapping(source = "current.visibility", target = "visibility")
    @Mapping(source = "current.windSpeed", target = "wind.speed")
    @Mapping(source = "current.datetime", target = "datetime")
    @Mapping(source = "current.sunrise", target = "sys.sunrise")
    @Mapping(source = "current.sunset", target = "sys.sunset")
    @Mapping(source = "timezoneOffset", target = "timezone")
    @Mapping(expression = "java(city)", target = "name")
    WeatherResponse from(OpenWeatherApiResponse dto, @Context String city);
}
