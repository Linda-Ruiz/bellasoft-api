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

/** Capa de negocio de CategoriaTratamiento: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class CategoriaTratamientoService {

    private final CategoriaTratamientoRepository repo;

    @Transactional(readOnly = true)
    public List<CategoriaTratamiento> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public CategoriaTratamiento buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Categoría con id " + id));
    }

    @Transactional
    public CategoriaTratamiento guardar(CategoriaTratamiento e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public CategoriaTratamiento actualizar(Integer id, CategoriaTratamiento e) {
        CategoriaTratamiento existente = buscarPorId(id);
        e.setIdCategoria(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idCategoria");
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
    private void resolverRelaciones(CategoriaTratamiento e) {
    }

    private void validar(CategoriaTratamiento e) {
        repo.findByNombreIgnoreCase(e.getNombre())
                .filter(x -> !x.getIdCategoria().equals(e.getIdCategoria()))
                .ifPresent(x -> { throw new ConflictoException("Ya existe una categoría con ese nombre"); });
    }
}
