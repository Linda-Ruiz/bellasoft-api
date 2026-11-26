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

/** Capa de negocio de Pago: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository repo;

    private final FacturaService facturaService;
    private final UsuarioService usuarioService;
    private final FacturaRepository facturaRepository;

    @Transactional(readOnly = true)
    public List<Pago> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Pago buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Pago con id " + id));
    }

    @Transactional
    public Pago guardar(Pago e) {
        resolverRelaciones(e);
        Factura f = e.getFactura();
        if ("Anulada".equals(f.getEstadoPago())) {
            throw new ReglaNegocioException("No se pueden registrar pagos en una factura anulada.");
        }
        BigDecimal saldo = f.getTotal().subtract(pagadoDe(f));
        if (e.getMonto().compareTo(saldo) > 0) {
            throw new ReglaNegocioException("El monto (" + e.getMonto() + ") supera el saldo pendiente (" + saldo + ").");
        }
        Pago guardado = repo.saveAndFlush(e);
        recalcularEstado(f);
        return guardado;
    }

    @Transactional
    public void eliminar(Integer id) {
        Pago p = buscarPorId(id);
        Factura f = p.getFactura();
        repo.delete(p);
        repo.flush();
        recalcularEstado(f);
    }

    @Transactional(readOnly = true)
    public List<Pago> listarPorFactura(Integer idFactura) {
        return repo.findByFacturaIdFactura(idFactura);
    }

    private BigDecimal pagadoDe(Factura f) {
        BigDecimal suma = repo.sumarPorFactura(f.getIdFactura());
        return suma == null ? BigDecimal.ZERO : suma;
    }

    /** Pendiente (sin pagos) -> Parcial (pagó algo) -> Pagada (cubrió el total). */
    private void recalcularEstado(Factura f) {
        if ("Anulada".equals(f.getEstadoPago())) {
            return;
        }
        BigDecimal pagado = pagadoDe(f);
        String estado;
        if (pagado.signum() == 0) {
            estado = "Pendiente";
        } else if (pagado.compareTo(f.getTotal()) >= 0) {
            estado = "Pagada";
        } else {
            estado = "Parcial";
        }
        f.setEstadoPago(estado);
        facturaRepository.saveAndFlush(f);
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(Pago e) {
        if (e.getFactura() == null || e.getFactura().getIdFactura() == null) {
            throw new ReglaNegocioException("Debe indicar factura (factura.idFactura)");
        }
        e.setFactura(facturaService.buscarPorId(e.getFactura().getIdFactura()));
        if (e.getRegistradoPor() != null) {
            if (e.getRegistradoPor().getIdUsuario() == null) {
                throw new ReglaNegocioException("Si envía quien registra (registradoPor) debe incluir registradoPor.idUsuario");
            }
            e.setRegistradoPor(usuarioService.buscarPorId(e.getRegistradoPor().getIdUsuario()));
        }
    }

    private void validar(Pago e) {
    }
}
