package com.example.job;

import com.example.dto.WeatherResponse;
import com.google.common.cache.LoadingCache;
import io.quarkus.arc.properties.IfBuildProperty;
import io.quarkus.scheduler.Scheduled;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@ApplicationScoped
@IfBuildProperty(name = "cache.polling.enabled", stringValue = "true")
public class CachePollingJob {
    @Inject
    LoadingCache<String, WeatherResponse> cache;

    @Inject
    Logger logger;

    @PostConstruct
    void init() {
        logger.info("Cache polling job is enabled");
    }

    @Scheduled(every = "{cache.polling.period}")
    void refreshCacheValues() {
        logger.info("Refreshing cache values");
        cache.asMap().keySet().forEach(cache::refresh);
    }
}
