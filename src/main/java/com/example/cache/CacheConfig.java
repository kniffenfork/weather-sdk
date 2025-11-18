package com.example.cache;

import com.example.dto.WeatherResponse;
import com.example.service.WeatherService;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Produces;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;

@ApplicationScoped
public class CacheConfig {
    @ConfigProperty(name = "cache.ttl")
    Duration ttl;

    @ConfigProperty(name = "cache.max-size")
    Integer maxSize;

    @Produces
    @ApplicationScoped
    public CacheLoader<String, WeatherResponse> cacheLoader(WeatherService weatherService) {
        return CacheLoader.from(weatherService::getWeather);
    }

    @Produces
    @ApplicationScoped
    public LoadingCache<String, WeatherResponse> cache(CacheLoader<String, WeatherResponse> cacheLoader) {
        return CacheBuilder.newBuilder()
                .expireAfterWrite(ttl)
                .maximumSize(maxSize)
                .build(cacheLoader);
    }
}
