package com.bellasoft.api.controller;

import com.bellasoft.api.model.*;
import com.bellasoft.api.service.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Capa de presentación: recibe las peticiones HTTP de /api/sesiones-tratamiento y responde JSON. */
@RestController
@RequestMapping("/api/sesiones-tratamiento")
@RequiredArgsConstructor
public class SesionTratamientoController {

    private final SesionTratamientoService service;

    @GetMapping
    public List<SesionTratamiento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public SesionTratamiento obtener(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SesionTratamiento crear(@Valid @RequestBody SesionTratamiento cuerpo) {
        return service.guardar(cuerpo);
    }

    @PutMapping("/{id}")
    public SesionTratamiento actualizar(@PathVariable Integer id, @Valid @RequestBody SesionTratamiento cuerpo) {
        return service.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
