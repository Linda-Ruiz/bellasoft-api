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

/** Capa de negocio de PacienteTratamiento: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class PacienteTratamientoService {

    private final PacienteTratamientoRepository repo;

    private final PacienteService pacienteService;
    private final TratamientoService tratamientoService;
    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<PacienteTratamiento> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public PacienteTratamiento buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Tratamiento del paciente con id " + id));
    }

    @Transactional
    public PacienteTratamiento guardar(PacienteTratamiento e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public PacienteTratamiento actualizar(Integer id, PacienteTratamiento e) {
        PacienteTratamiento existente = buscarPorId(id);
        e.setIdPacienteTratamiento(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idPacienteTratamiento");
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
    private void resolverRelaciones(PacienteTratamiento e) {
        if (e.getPaciente() == null || e.getPaciente().getIdPaciente() == null) {
            throw new ReglaNegocioException("Debe indicar paciente (paciente.idPaciente)");
        }
        e.setPaciente(pacienteService.buscarPorId(e.getPaciente().getIdPaciente()));
        if (e.getTratamiento() == null || e.getTratamiento().getIdTratamiento() == null) {
            throw new ReglaNegocioException("Debe indicar tratamiento (tratamiento.idTratamiento)");
        }
        e.setTratamiento(tratamientoService.buscarPorId(e.getTratamiento().getIdTratamiento()));
        if (e.getProfesional() == null || e.getProfesional().getIdUsuario() == null) {
            throw new ReglaNegocioException("Debe indicar profesional (profesional.idUsuario)");
        }
        e.setProfesional(usuarioService.buscarPorId(e.getProfesional().getIdUsuario()));
    }

    private void validar(PacienteTratamiento e) {
        if (e.getSesionesRealizadas() > e.getSesionesTotales()) {
            throw new ReglaNegocioException("Las sesiones realizadas no pueden superar las sesiones totales");
        }
    }
}
