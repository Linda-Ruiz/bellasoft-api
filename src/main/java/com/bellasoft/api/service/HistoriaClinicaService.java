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

/** Capa de negocio de HistoriaClinica: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class HistoriaClinicaService {

    private final HistoriaClinicaRepository repo;

    private final PacienteService pacienteService;

    @Transactional(readOnly = true)
    public List<HistoriaClinica> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public HistoriaClinica buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Historia clínica con id " + id));
    }

    @Transactional
    public HistoriaClinica guardar(HistoriaClinica e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public HistoriaClinica actualizar(Integer id, HistoriaClinica e) {
        HistoriaClinica existente = buscarPorId(id);
        e.setIdHistoria(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idHistoria", "updatedAt");
        return repo.saveAndFlush(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        buscarPorId(id);
        repo.deleteById(id);
        repo.flush();
    }

    @Transactional(readOnly = true)
    public HistoriaClinica buscarPorPaciente(Integer idPaciente) {
        return repo.findByPacienteIdPaciente(idPaciente).orElseThrow(
                () -> new RecursoNoEncontradoException("El paciente " + idPaciente + " no tiene historia clínica"));
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(HistoriaClinica e) {
        if (e.getPaciente() == null || e.getPaciente().getIdPaciente() == null) {
            throw new ReglaNegocioException("Debe indicar paciente (paciente.idPaciente)");
        }
        e.setPaciente(pacienteService.buscarPorId(e.getPaciente().getIdPaciente()));
    }

    private void validar(HistoriaClinica e) {
        repo.findByPacienteIdPaciente(e.getPaciente().getIdPaciente())
                .filter(x -> !x.getIdHistoria().equals(e.getIdHistoria()))
                .ifPresent(x -> { throw new ConflictoException("Ese paciente ya tiene historia clínica"); });
    }
}
