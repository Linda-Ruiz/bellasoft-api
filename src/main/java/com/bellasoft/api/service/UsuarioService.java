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

/** Capa de negocio de Usuario: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;

    private final RolService rolService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Usuario con id " + id));
    }

    @Transactional
    public Usuario guardar(Usuario e) {
        resolverRelaciones(e);
        validar(e);
        if (e.getPassword() == null || e.getPassword().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria");
        }
        e.setPasswordHash(passwordEncoder.encode(e.getPassword()));
        e.setPassword(null);
        return repo.saveAndFlush(e);
    }
    @Transactional
    public Usuario actualizar(Integer id, Usuario e) {
        Usuario existente = buscarPorId(id);
        e.setIdUsuario(id);
        resolverRelaciones(e);
        validar(e);
        String nuevaClave = e.getPassword();
        BeanUtils.copyProperties(e, existente, "idUsuario", "passwordHash", "password", "createdAt", "updatedAt");
        // Si no se envía contraseña se conserva la actual
        if (nuevaClave != null && !nuevaClave.isBlank()) {
            existente.setPasswordHash(passwordEncoder.encode(nuevaClave));
        }
        return repo.saveAndFlush(existente);
    }
    @Transactional
    public void eliminar(Integer id) {
        buscarPorId(id);
        repo.deleteById(id);
        repo.flush();
    }

    /** Borrado lógico: el usuario deja de poder iniciar sesión pero se conserva su historial. */
    @Transactional
    public Usuario desactivar(Integer id) {
        Usuario u = buscarPorId(id);
        u.setActivo(false);
        return repo.saveAndFlush(u);
    }

    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(Usuario e) {
        if (e.getRol() == null || e.getRol().getIdRol() == null) {
            throw new ReglaNegocioException("Debe indicar rol (rol.idRol)");
        }
        e.setRol(rolService.buscarPorId(e.getRol().getIdRol()));
    }

    private void validar(Usuario e) {
        repo.findByEmailIgnoreCase(e.getEmail())
                .filter(x -> !x.getIdUsuario().equals(e.getIdUsuario()))
                .ifPresent(x -> { throw new ConflictoException("Ya existe un usuario con ese correo"); });
    }
}
