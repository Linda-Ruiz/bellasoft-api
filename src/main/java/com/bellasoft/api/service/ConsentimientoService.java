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

/** Capa de negocio de Consentimiento: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class ConsentimientoService {

    private final ConsentimientoRepository repo;

    private final PacienteService pacienteService;
    private final TratamientoService tratamientoService;

    @Transactional(readOnly = true)
    public List<Consentimiento> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Consentimiento buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Consentimiento con id " + id));
    }

    @Transactional
    public Consentimiento guardar(Consentimiento e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public Consentimiento actualizar(Integer id, Consentimiento e) {
        Consentimiento existente = buscarPorId(id);
        e.setIdConsentimiento(id);
        resolverRelaciones(e);
        if (e.getFechaFirma() == null) {
            e.setFechaFirma(existente.getFechaFirma());
        }
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idConsentimiento");
        return repo.saveAndFlush(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        buscarPorId(id);
        repo.deleteById(id);
        repo.flush();
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(Consentimiento e) {
        if (e.getPaciente() == null || e.getPaciente().getIdPaciente() == null) {
            throw new ReglaNegocioException("Debe indicar paciente (paciente.idPaciente)");
        }
        e.setPaciente(pacienteService.buscarPorId(e.getPaciente().getIdPaciente()));
        if (e.getTratamiento() == null || e.getTratamiento().getIdTratamiento() == null) {
            throw new ReglaNegocioException("Debe indicar tratamiento (tratamiento.idTratamiento)");
        }
        e.setTratamiento(tratamientoService.buscarPorId(e.getTratamiento().getIdTratamiento()));
    }

    private void validar(Consentimiento e) {
    }
}
