package com.faal.exceptions;

public class BadRequestException extends RuntimeException {

    /**
     *
     */
    private static final long serialVersionUID = 1L;

    public BadRequestException(String entity, Object value) {
        super(entity + " Bad request with the value : " + value);
    }

    public BadRequestException(String message) {
        super(message);
    }

}
