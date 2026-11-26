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

/** Capa de negocio de Tratamiento: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class TratamientoService {

    private final TratamientoRepository repo;

    private final CategoriaTratamientoService categoriaTratamientoService;

    @Transactional(readOnly = true)
    public List<Tratamiento> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Tratamiento buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Tratamiento con id " + id));
    }

    @Transactional
    public Tratamiento guardar(Tratamiento e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }

    @Transactional
    public Tratamiento actualizar(Integer id, Tratamiento e) {
        Tratamiento existente = buscarPorId(id);
        e.setIdTratamiento(id);
        resolverRelaciones(e);
        validar(e);
        // PUT = reemplazo completo: se copian los campos recibidos sobre el registro existente
        BeanUtils.copyProperties(e, existente, "idTratamiento");
        return repo.saveAndFlush(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        buscarPorId(id);
        repo.deleteById(id);
        repo.flush();
    }

    @Transactional(readOnly = true)
    public List<Tratamiento> listarActivos() {
        return repo.findByActivoTrue();
    }

    @Transactional
    public Tratamiento desactivar(Integer id) {
        Tratamiento t = buscarPorId(id);
        t.setActivo(false);
        return repo.saveAndFlush(t);
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(Tratamiento e) {
        if (e.getCategoria() == null || e.getCategoria().getIdCategoria() == null) {
            throw new ReglaNegocioException("Debe indicar categoría (categoria.idCategoria)");
        }
        e.setCategoria(categoriaTratamientoService.buscarPorId(e.getCategoria().getIdCategoria()));
    }

    private void validar(Tratamiento e) {
        repo.findByNombreIgnoreCase(e.getNombre())
                .filter(x -> !x.getIdTratamiento().equals(e.getIdTratamiento()))
                .ifPresent(x -> { throw new ConflictoException("Ya existe un tratamiento con ese nombre"); });
    }
}
