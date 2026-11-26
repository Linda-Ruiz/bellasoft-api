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

/** Capa de negocio de Permiso: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class PermisoService {

    private final PermisoRepository repo;

    @Transactional(readOnly = true)
    public List<Permiso> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Permiso buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Permiso con id " + id));
    }

    @Transactional
    public Permiso guardar(Permiso e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public Permiso actualizar(Integer id, Permiso e) {
        Permiso existente = buscarPorId(id);
        e.setIdPermiso(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idPermiso");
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
    private void resolverRelaciones(Permiso e) {
    }

    private void validar(Permiso e) {
        repo.findByModuloAndAccion(e.getModulo(), e.getAccion())
                .filter(x -> !x.getIdPermiso().equals(e.getIdPermiso()))
                .ifPresent(x -> { throw new ConflictoException("Ya existe ese permiso (módulo + acción)"); });
    }
}
