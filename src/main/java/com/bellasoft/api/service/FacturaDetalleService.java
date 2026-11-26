package com.bellasoft.api.service;

import com.bellasoft.api.exception.*;
import com.bellasoft.api.model.*;
import com.bellasoft.api.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Capa de negocio de FacturaDetalle: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class FacturaDetalleService {

    private final FacturaDetalleRepository repo;

    private final FacturaService facturaService;
    private final TratamientoService tratamientoService;

    @Transactional(readOnly = true)
    public List<FacturaDetalle> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public FacturaDetalle buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Detalle de factura con id " + id));
    }

    @Transactional
    public FacturaDetalle guardar(FacturaDetalle e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public FacturaDetalle actualizar(Integer id, FacturaDetalle e) {
        FacturaDetalle existente = buscarPorId(id);
        e.setIdDetalle(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idDetalle");
        return repo.saveAndFlush(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        buscarPorId(id);
        repo.deleteById(id);
        repo.flush();
    }

    @Transactional(readOnly = true)
    public List<FacturaDetalle> listarPorFactura(Integer idFactura) {
        return repo.findByFacturaIdFactura(idFactura);
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(FacturaDetalle e) {
        if (e.getFactura() == null || e.getFactura().getIdFactura() == null) {
            throw new ReglaNegocioException("Debe indicar factura (factura.idFactura)");
        }
        e.setFactura(facturaService.buscarPorId(e.getFactura().getIdFactura()));
        if (e.getTratamiento() != null) {
            if (e.getTratamiento().getIdTratamiento() == null) {
                throw new ReglaNegocioException("Si envía tratamiento debe incluir tratamiento.idTratamiento");
            }
            e.setTratamiento(tratamientoService.buscarPorId(e.getTratamiento().getIdTratamiento()));
        }
    }

    private void validar(FacturaDetalle e) {
        if ("Anulada".equals(e.getFactura().getEstadoPago())) {
            throw new ReglaNegocioException("No se puede modificar el detalle de una factura anulada.");
        }
        BigDecimal esperado = e.getPrecioUnitario().multiply(BigDecimal.valueOf(e.getCantidad()));
        if (e.getSubtotal().compareTo(esperado) != 0) {
            throw new ReglaNegocioException("El subtotal debe ser cantidad x precio unitario (" + esperado + ").");
        }
    }
}
