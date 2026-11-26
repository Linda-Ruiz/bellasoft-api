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

/** Capa de presentación: recibe las peticiones HTTP de /api/categorias-tratamiento y responde JSON. */
@RestController
@RequestMapping("/api/categorias-tratamiento")
@RequiredArgsConstructor
public class CategoriaTratamientoController {

    private final CategoriaTratamientoService service;

    @GetMapping
    public List<CategoriaTratamiento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public CategoriaTratamiento obtener(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaTratamiento crear(@Valid @RequestBody CategoriaTratamiento cuerpo) {
        return service.guardar(cuerpo);
    }

    @PutMapping("/{id}")
    public CategoriaTratamiento actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaTratamiento cuerpo) {
        return service.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
