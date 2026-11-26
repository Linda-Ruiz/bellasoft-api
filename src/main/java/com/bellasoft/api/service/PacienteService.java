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

/** Capa de negocio de Paciente: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository repo;

    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<Paciente> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Paciente buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Paciente con id " + id));
    }

    @Transactional
    public Paciente guardar(Paciente e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public Paciente actualizar(Integer id, Paciente e) {
        Paciente existente = buscarPorId(id);
        e.setIdPaciente(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idPaciente", "fechaRegistro");
        return repo.saveAndFlush(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        buscarPorId(id);
        repo.deleteById(id);
        repo.flush();
    }

    /** Buscador por nombre o documento (igual que buscarPacientes() del JS). */
    @Transactional(readOnly = true)
    public List<Paciente> buscar(String texto) {
        return repo.buscar(texto.trim());
    }

    @Transactional
    public Paciente desactivar(Integer id) {
        Paciente p = buscarPorId(id);
        p.setEstado("Inactivo");
        return repo.saveAndFlush(p);
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(Paciente e) {
        if (e.getCreatedBy() != null) {
            if (e.getCreatedBy().getIdUsuario() == null) {
                throw new ReglaNegocioException("Si envía registrado por (createdBy) debe incluir createdBy.idUsuario");
            }
            e.setCreatedBy(usuarioService.buscarPorId(e.getCreatedBy().getIdUsuario()));
        }
    }

    private void validar(Paciente e) {
        repo.findByTipoDocumentoAndNumeroDocumento(e.getTipoDocumento(), e.getNumeroDocumento())
                .filter(x -> !x.getIdPaciente().equals(e.getIdPaciente()))
                .ifPresent(x -> { throw new ConflictoException("Ya existe un paciente con ese documento"); });
    }
}
