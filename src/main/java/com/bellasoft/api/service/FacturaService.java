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

/** Capa de negocio de Factura: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class FacturaService {

    private final FacturaRepository repo;

    private final PacienteService pacienteService;
    private final UsuarioService usuarioService;
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public List<Factura> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Factura buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Factura con id " + id));
    }

    @Transactional
    public Factura guardar(Factura e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public Factura actualizar(Integer id, Factura e) {
        Factura existente = buscarPorId(id);
        e.setIdFactura(id);
        resolverRelaciones(e);
        if (e.getFechaEmision() == null) {
            e.setFechaEmision(existente.getFechaEmision());
        }
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idFactura");
        return repo.saveAndFlush(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        buscarPorId(id);
        repo.deleteById(id);
        repo.flush();
    }

    @Transactional(readOnly = true)
    public List<Factura> listarPorPaciente(Integer idPaciente) {
        return repo.findByPacienteIdPacienteOrderByFechaEmisionDesc(idPaciente);
    }

    @Transactional
    public Factura anular(Integer id) {
        Factura f = buscarPorId(id);
        if ("Anulada".equals(f.getEstadoPago())) {
            throw new ReglaNegocioException("La factura ya está anulada.");
        }
        BigDecimal pagado = pagoRepository.sumarPorFactura(id);
        if (pagado != null && pagado.signum() > 0) {
            throw new ReglaNegocioException("La factura tiene pagos registrados; elimínalos antes de anularla.");
        }
        f.setEstadoPago("Anulada");
        return repo.saveAndFlush(f);
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(Factura e) {
        if (e.getPaciente() == null || e.getPaciente().getIdPaciente() == null) {
            throw new ReglaNegocioException("Debe indicar paciente (paciente.idPaciente)");
        }
        e.setPaciente(pacienteService.buscarPorId(e.getPaciente().getIdPaciente()));
        if (e.getCreatedBy() != null) {
            if (e.getCreatedBy().getIdUsuario() == null) {
                throw new ReglaNegocioException("Si envía emisor (createdBy) debe incluir createdBy.idUsuario");
            }
            e.setCreatedBy(usuarioService.buscarPorId(e.getCreatedBy().getIdUsuario()));
        }
    }

    private void validar(Factura e) {
        repo.findByNumeroFactura(e.getNumeroFactura())
                .filter(x -> !x.getIdFactura().equals(e.getIdFactura()))
                .ifPresent(x -> { throw new ConflictoException("Ya existe una factura con ese número"); });
        // total = subtotal - descuento + impuesto (igual que calcula facturación en el JS)
        if (e.getDescuento().compareTo(e.getSubtotal()) > 0) {
            throw new ReglaNegocioException("El descuento no puede superar el subtotal.");
        }
        BigDecimal esperado = e.getSubtotal().subtract(e.getDescuento()).add(e.getImpuesto());
        if (e.getTotal().compareTo(esperado) != 0) {
            throw new ReglaNegocioException("El total debe ser subtotal - descuento + impuesto (" + esperado + ").");
        }
    }
}
