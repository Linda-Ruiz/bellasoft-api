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

/** Capa de presentación: recibe las peticiones HTTP de /api/pacientes-tratamientos y responde JSON. */
@RestController
@RequestMapping("/api/pacientes-tratamientos")
@RequiredArgsConstructor
public class PacienteTratamientoController {

    private final PacienteTratamientoService service;

    @GetMapping
    public List<PacienteTratamiento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PacienteTratamiento obtener(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PacienteTratamiento crear(@Valid @RequestBody PacienteTratamiento cuerpo) {
        return service.guardar(cuerpo);
    }

    @PutMapping("/{id}")
    public PacienteTratamiento actualizar(@PathVariable Integer id, @Valid @RequestBody PacienteTratamiento cuerpo) {
        return service.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
