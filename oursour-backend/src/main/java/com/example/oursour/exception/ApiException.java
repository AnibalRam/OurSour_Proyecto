package com.example.oursour.exception;

import org.springframework.http.HttpStatus;

/** Error de negocio con el código HTTP que debe recibir la app (400, 401, 404, 409...). */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
