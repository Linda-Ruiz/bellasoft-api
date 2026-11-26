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

/** Capa de presentación: recibe las peticiones HTTP de /api/facturas y responde JSON. */
@RestController
@RequestMapping("/api/facturas")
@RequiredArgsConstructor
public class FacturaController {

    private final FacturaService service;

    private final FacturaDetalleService detalleService;
    private final PagoService pagoService;

    @GetMapping
    public List<Factura> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Factura obtener(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Factura crear(@Valid @RequestBody Factura cuerpo) {
        return service.guardar(cuerpo);
    }

    @PutMapping("/{id}")
    public Factura actualizar(@PathVariable Integer id, @Valid @RequestBody Factura cuerpo) {
        return service.actualizar(id, cuerpo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        service.eliminar(id);
    }

    @GetMapping("/paciente/{idPaciente}")
    public List<Factura> porPaciente(@PathVariable Integer idPaciente) {
        return service.listarPorPaciente(idPaciente);
    }

    @GetMapping("/{id}/detalles")
    public List<FacturaDetalle> detalles(@PathVariable Integer id) {
        service.buscarPorId(id);
        return detalleService.listarPorFactura(id);
    }

    @GetMapping("/{id}/pagos")
    public List<Pago> pagos(@PathVariable Integer id) {
        service.buscarPorId(id);
        return pagoService.listarPorFactura(id);
    }

    @PatchMapping("/{id}/anular")
    public Factura anular(@PathVariable Integer id) {
        return service.anular(id);
    }
}
