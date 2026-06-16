package com.rental.config.exception;

import lombok.Getter;

/** Excepción de negocio con código HTTP asociado. */
@Getter
public class BusinessException extends RuntimeException {

    private final int statusCode;

    public BusinessException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
}
