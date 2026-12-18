package com.proyecto.Backend.exceptions;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {
    private Integer statusCode;
    private String message;

    

    public class UsuarioAlreadyExistsException extends RuntimeException {
	private String message;

    public UsuarioAlreadyExistsException() {}

    public UsuarioAlreadyExistsException(String msg) {
        super(msg);
        this.message = msg;
    }
}
}
