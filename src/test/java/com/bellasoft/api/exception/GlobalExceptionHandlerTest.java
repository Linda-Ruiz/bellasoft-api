package com.bellasoft.api.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void noEncontradoEs404() {
        ResponseEntity<ApiError> r = handler.noEncontrado(new RecursoNoEncontradoException("no existe"));
        assertEquals(HttpStatus.NOT_FOUND, r.getStatusCode());
        assertNotNull(r.getBody());
        assertEquals(404, r.getBody().getEstado());
        assertEquals("no existe", r.getBody().getMensaje());
    }

    @Test
    void reglaNegocioEs400() {
        ResponseEntity<ApiError> r = handler.reglaNegocio(new ReglaNegocioException("regla"));
        assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode());
        assertEquals("regla", r.getBody().getMensaje());
    }

    @Test
    void conflictoEs409() {
        ResponseEntity<ApiError> r = handler.conflicto(new ConflictoException("duplicado"));
        assertEquals(HttpStatus.CONFLICT, r.getStatusCode());
        assertEquals(409, r.getBody().getEstado());
        assertEquals("Conflict", r.getBody().getError());
    }
}
