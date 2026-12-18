package com.proyecto.Backend.exceptions;

import org.springframework.http.HttpStatus;

public class PersonalException extends RuntimeException {
    private final HttpStatus status;

    public PersonalException(String message) {
        this(HttpStatus.BAD_REQUEST, message);
    }

    public PersonalException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
