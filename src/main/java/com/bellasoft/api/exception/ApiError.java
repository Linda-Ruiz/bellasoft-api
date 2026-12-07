package com.bellasoft.api.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato único de respuesta cuando algo sale mal.
 * Es una clase normal (no un record) para compilar con cualquier JDK/IDE configurado
 * con un nivel de lenguaje anterior a Java 16.
 */
public class ApiError {

    private final LocalDateTime fecha;
    private final int estado;
    private final String error;
    private final String mensaje;
    private final List<String> detalles;

    public ApiError(LocalDateTime fecha, int estado, String error, String mensaje, List<String> detalles) {
        this.fecha = fecha;
        this.estado = estado;
        this.error = error;
        this.mensaje = mensaje;
        this.detalles = detalles;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public int getEstado() {
        return estado;
    }

    public String getError() {
        return error;
    }

    public String getMensaje() {
        return mensaje;
    }

    public List<String> getDetalles() {
        return detalles;
    }
}
