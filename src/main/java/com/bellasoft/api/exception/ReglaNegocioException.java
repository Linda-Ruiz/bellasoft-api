package com.bellasoft.api.exception;

/** Los datos incumplen una regla del negocio -> HTTP 400. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
