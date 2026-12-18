package com.proyecto.Backend.exceptions;

import org.springframework.http.HttpStatus;

public class DigitalDocumentException extends RuntimeException {
    private final HttpStatus status;

    public DigitalDocumentException(String message) {
        this(HttpStatus.BAD_REQUEST, message);
    }

    public DigitalDocumentException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public DigitalDocumentException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
