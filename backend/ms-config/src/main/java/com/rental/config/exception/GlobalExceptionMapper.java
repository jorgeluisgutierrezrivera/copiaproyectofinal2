package com.rental.config.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.OffsetDateTime;
import java.util.Map;

/** Traduce BusinessException al formato de error estándar { status, error, timestamp }. */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<BusinessException> {

    @Override
    public Response toResponse(BusinessException ex) {
        return Response.status(ex.getStatusCode())
                .entity(Map.of(
                        "status", ex.getStatusCode(),
                        "error", ex.getMessage(),
                        "timestamp", OffsetDateTime.now().toString()))
                .build();
    }
}
