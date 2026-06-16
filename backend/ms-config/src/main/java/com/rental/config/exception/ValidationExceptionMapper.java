package com.rental.config.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.stream.Collectors;

/** Unifica los errores de Bean Validation al formato { status, error, timestamp }. */
@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException ex) {
        String mensaje = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of(
                        "status", 400,
                        "error", mensaje.isBlank() ? "Solicitud inválida" : mensaje,
                        "timestamp", OffsetDateTime.now().toString()))
                .build();
    }
}
