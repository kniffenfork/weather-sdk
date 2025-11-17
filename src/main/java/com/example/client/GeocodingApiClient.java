package com.example.client;

import com.example.client.dto.CoordinatesResponse;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

@RegisterRestClient(configKey = "geocoding-api")
public interface GeocodingApiClient {
    @GET
    List<CoordinatesResponse> getCoordinates(
            @QueryParam("q") String query,
            @QueryParam("limit") int limit,
            @QueryParam("appid") String apiKey
    );
}
