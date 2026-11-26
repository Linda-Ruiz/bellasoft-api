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

/** Capa de negocio de Rol: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class RolService {

    private final RolRepository repo;

    @Transactional(readOnly = true)
    public List<Rol> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Rol buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Rol con id " + id));
    }

    @Transactional
    public Rol guardar(Rol e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public Rol actualizar(Integer id, Rol e) {
        Rol existente = buscarPorId(id);
        e.setIdRol(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idRol");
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
    private void resolverRelaciones(Rol e) {
    }

    private void validar(Rol e) {
        repo.findByNombreIgnoreCase(e.getNombre())
                .filter(x -> !x.getIdRol().equals(e.getIdRol()))
                .ifPresent(x -> { throw new ConflictoException("Ya existe un rol con ese nombre"); });
    }
}
