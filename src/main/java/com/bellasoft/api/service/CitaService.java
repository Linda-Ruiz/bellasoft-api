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

/** Capa de negocio de Cita: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class CitaService {

    private final CitaRepository repo;

    private final PacienteService pacienteService;
    private final TratamientoService tratamientoService;
    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<Cita> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Cita buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Cita con id " + id));
    }

    @Transactional
    public Cita guardar(Cita e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public Cita actualizar(Integer id, Cita e) {
        Cita existente = buscarPorId(id);
        e.setIdCita(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idCita", "createdAt", "updatedAt");
        return repo.saveAndFlush(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        buscarPorId(id);
        repo.deleteById(id);
        repo.flush();
    }

    @Transactional(readOnly = true)
    public List<Cita> listarPorFecha(LocalDate fecha) {
        return repo.findByFechaOrderByHoraInicio(fecha);
    }

    @Transactional
    public Cita cancelar(Integer id, String motivo) {
        Cita c = buscarPorId(id);
        if ("Atendida".equals(c.getEstado())) {
            throw new ReglaNegocioException("No se puede cancelar una cita que ya fue atendida.");
        }
        c.setEstado("Cancelada");
        c.setMotivoCancelacion(motivo);
        return repo.saveAndFlush(c);
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(Cita e) {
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
        if (e.getCreatedBy() != null) {
            if (e.getCreatedBy().getIdUsuario() == null) {
                throw new ReglaNegocioException("Si envía creador (createdBy) debe incluir createdBy.idUsuario");
            }
            e.setCreatedBy(usuarioService.buscarPorId(e.getCreatedBy().getIdUsuario()));
        }
    }

    private void validar(Cita e) {
        // Regla del JS: la hora de fin debe ser posterior a la de inicio
        if (!e.getHoraFin().isAfter(e.getHoraInicio())) {
            throw new ReglaNegocioException("La hora de fin debe ser posterior a la hora de inicio.");
        }
        boolean vigente = "Programada".equals(e.getEstado()) || "Confirmada".equals(e.getEstado());
        if (vigente) {
            if (!Boolean.TRUE.equals(e.getTratamiento().getActivo())) {
                throw new ReglaNegocioException("El tratamiento está inactivo.");
            }
            if (!"Activo".equals(e.getPaciente().getEstado())) {
                throw new ReglaNegocioException("El paciente está inactivo.");
            }
            Usuario prof = e.getProfesional();
            if (!"Profesional".equalsIgnoreCase(prof.getRol().getNombre()) || !Boolean.TRUE.equals(prof.getActivo())) {
                throw new ReglaNegocioException("El usuario seleccionado no es un profesional activo.");
            }
            // Regla del JS: no puede haber cruce de horario (hayCruceDeHorario)
            Integer excluir = e.getIdCita() == null ? 0 : e.getIdCita();
            long cruces = repo.contarCruces(prof.getIdUsuario(), e.getFecha(), e.getHoraInicio(), e.getHoraFin(), excluir);
            if (cruces > 0) {
                throw new ConflictoException("Ese horario se cruza con otra cita del profesional.");
            }
        }
    }
}
