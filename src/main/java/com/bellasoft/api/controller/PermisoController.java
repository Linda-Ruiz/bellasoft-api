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

/** Capa de presentación: recibe las peticiones HTTP de /api/permisos y responde JSON. */
@RestController
@RequestMapping("/api/permisos")
@RequiredArgsConstructor
public class PermisoController {

    private final PermisoService service;

    @GetMapping
    public List<Permiso> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Permiso obtener(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Permiso crear(@Valid @RequestBody Permiso cuerpo) {
        return service.guardar(cuerpo);
    }

    @PutMapping("/{id}")
    public Permiso actualizar(@PathVariable Integer id, @Valid @RequestBody Permiso cuerpo) {
        return service.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }
}
