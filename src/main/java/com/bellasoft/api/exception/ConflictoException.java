package com.bellasoft.api.exception;

/** Choca con datos existentes (duplicado, cruce de horario) -> HTTP 409. */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
