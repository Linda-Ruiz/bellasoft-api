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

/** Capa de presentación: recibe las peticiones HTTP de /api/citas y responde JSON. */
@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService service;

    @GetMapping
    public List<Cita> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Cita obtener(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cita crear(@Valid @RequestBody Cita cuerpo) {
        return service.guardar(cuerpo);
    }

    @PutMapping("/{id}")
    public Cita actualizar(@PathVariable Integer id, @Valid @RequestBody Cita cuerpo) {
        return service.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }

    @GetMapping("/fecha/{fecha}")
    public List<Cita> porFecha(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return service.listarPorFecha(fecha);
    }

    @PatchMapping("/{id}/cancelar")
    public Cita cancelar(@PathVariable Integer id, @RequestParam(required = false) String motivo) {
        return service.cancelar(id, motivo);
    }
}
