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

/** Capa de negocio de Auditoria: aquí viven las validaciones y reglas. */
@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository repo;

    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<Auditoria> listar() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Auditoria buscarPorId(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe Registro de auditoría con id " + id));
    }

    @Transactional
    public Auditoria guardar(Auditoria e) {
        resolverRelaciones(e);
        validar(e);
        return repo.saveAndFlush(e);
    }


    // ---------- Reglas ----------

    /** Comprueba que cada relación enviada (solo con su id) exista y la reemplaza por el registro completo. */
    private void resolverRelaciones(Auditoria e) {
        if (e.getUsuario() != null) {
            if (e.getUsuario().getIdUsuario() == null) {
                throw new ReglaNegocioException("Si envía usuario debe incluir usuario.idUsuario");
            }
            e.setUsuario(usuarioService.buscarPorId(e.getUsuario().getIdUsuario()));
        }
    }

    private void validar(Auditoria e) {
    }
}
