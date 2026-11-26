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

/** Capa de presentación: recibe las peticiones HTTP de /api/historias-clinicas y responde JSON. */
@RestController
@RequestMapping("/api/historias-clinicas")
@RequiredArgsConstructor
public class HistoriaClinicaController {

    private final HistoriaClinicaService service;

    @GetMapping
    public List<HistoriaClinica> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public HistoriaClinica obtener(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HistoriaClinica crear(@Valid @RequestBody HistoriaClinica cuerpo) {
        return service.guardar(cuerpo);
    }

    @PutMapping("/{id}")
    public HistoriaClinica actualizar(@PathVariable Integer id, @Valid @RequestBody HistoriaClinica cuerpo) {
        return service.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }

    @GetMapping("/paciente/{idPaciente}")
    public HistoriaClinica porPaciente(@PathVariable Integer idPaciente) {
        return service.buscarPorPaciente(idPaciente);
    }
}
