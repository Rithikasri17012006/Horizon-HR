package com.horizonhr.exception;

public class ServiceFailureException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ServiceFailureException(String message) {
        super(message);
    }

    public ServiceFailureException(String message, Throwable cause) {
        super(message, cause);
    }
}
