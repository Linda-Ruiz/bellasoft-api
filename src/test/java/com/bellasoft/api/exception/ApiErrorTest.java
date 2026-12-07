package com.bellasoft.api.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ApiErrorTest {

    @Test
    void guardaTodosLosCampos() {
        LocalDateTime ahora = LocalDateTime.now();
        ApiError e = new ApiError(ahora, 404, "Not Found", "No existe", List.of("detalle"));

        assertEquals(ahora, e.getFecha());
        assertEquals(404, e.getEstado());
        assertEquals("Not Found", e.getError());
        assertEquals("No existe", e.getMensaje());
        assertEquals(List.of("detalle"), e.getDetalles());
    }

    @Test
    void detallesPuedenIrVacios() {
        ApiError e = new ApiError(LocalDateTime.now(), 400, "Bad Request", "x", List.of());
        assertTrue(e.getDetalles().isEmpty());
    }
}
