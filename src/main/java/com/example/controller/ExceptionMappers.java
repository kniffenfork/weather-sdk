package com.example.controller;

import com.example.dto.ErrorResponse;
import com.example.service.exception.CoordinatesNotFoundException;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

public class ExceptionMappers {
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> mapException(CoordinatesNotFoundException e) {
        return RestResponse.status(RestResponse.Status.NOT_FOUND, new ErrorResponse(e.getMessage()));
    }

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> mapException(Exception e) {
        return RestResponse.status(RestResponse.Status.INTERNAL_SERVER_ERROR, new ErrorResponse(e.getMessage()));
    }
}
