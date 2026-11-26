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

/** Capa de negocio de SesionTratamiento: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class SesionTratamientoService {

    private final SesionTratamientoRepository repo;

    private final PacienteTratamientoService pacienteTratamientoService;
    private final CitaService citaService;

    @Transactional(readOnly = true)
    public List<SesionTratamiento> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public SesionTratamiento buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Sesión con id " + id));
    }

    @Transactional
    public SesionTratamiento guardar(SesionTratamiento e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public SesionTratamiento actualizar(Integer id, SesionTratamiento e) {
        SesionTratamiento existente = buscarPorId(id);
        e.setIdSesion(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idSesion");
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
    private void resolverRelaciones(SesionTratamiento e) {
        if (e.getPacienteTratamiento() == null || e.getPacienteTratamiento().getIdPacienteTratamiento() == null) {
            throw new ReglaNegocioException("Debe indicar tratamiento del paciente (pacienteTratamiento.idPacienteTratamiento)");
        }
        e.setPacienteTratamiento(pacienteTratamientoService.buscarPorId(e.getPacienteTratamiento().getIdPacienteTratamiento()));
        if (e.getCita() != null) {
            if (e.getCita().getIdCita() == null) {
                throw new ReglaNegocioException("Si envía cita debe incluir cita.idCita");
            }
            e.setCita(citaService.buscarPorId(e.getCita().getIdCita()));
        }
    }

    private void validar(SesionTratamiento e) {
    }
}
