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

/** Capa de presentación: recibe las peticiones HTTP de /api/tratamientos y responde JSON. */
@RestController
@RequestMapping("/api/tratamientos")
@RequiredArgsConstructor
public class TratamientoController {

    private final TratamientoService service;

    @GetMapping
    public List<Tratamiento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Tratamiento obtener(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tratamiento crear(@Valid @RequestBody Tratamiento cuerpo) {
        return service.guardar(cuerpo);
    }

    @PutMapping("/{id}")
    public Tratamiento actualizar(@PathVariable Integer id, @Valid @RequestBody Tratamiento cuerpo) {
        return service.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }

    @GetMapping("/activos")
    public List<Tratamiento> activos() {
        return service.listarActivos();
    }

    @PatchMapping("/{id}/desactivar")
    public Tratamiento desactivar(@PathVariable Integer id) {
        return service.desactivar(id);
    }
}
