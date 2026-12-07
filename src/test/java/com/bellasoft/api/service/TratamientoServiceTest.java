package com.bellasoft.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bellasoft.api.exception.ConflictoException;
import com.bellasoft.api.exception.RecursoNoEncontradoException;
import com.bellasoft.api.exception.ReglaNegocioException;
import com.bellasoft.api.model.CategoriaTratamiento;
import com.bellasoft.api.model.Tratamiento;
import com.bellasoft.api.repository.TratamientoRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TratamientoServiceTest {

    @Mock
    private TratamientoRepository repo;

    @Mock
    private CategoriaTratamientoService categoriaService;

    private TratamientoService service;
    private CategoriaTratamiento categoria;

    @BeforeEach
    void preparar() {
        service = new TratamientoService(repo, categoriaService);
        categoria = new CategoriaTratamiento();
        categoria.setIdCategoria(1);
        categoria.setNombre("Facial");
    }

    private Tratamiento nuevo(String nombre) {
        Tratamiento t = new Tratamiento();
        t.setNombre(nombre);
        CategoriaTratamiento ref = new CategoriaTratamiento();
        ref.setIdCategoria(1);
        t.setCategoria(ref);
        return t;
    }

    @Test
    void buscarPorIdInexistenteLanzaNoEncontrado() {
        when(repo.findById(99)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.buscarPorId(99));
    }

    @Test
    void guardarSinCategoriaLanzaReglaNegocio() {
        Tratamiento t = new Tratamiento();
        t.setNombre("Peeling");
        assertThrows(ReglaNegocioException.class, () -> service.guardar(t));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void guardarConNombreRepetidoLanzaConflicto() {
        Tratamiento existente = nuevo("Peeling");
        existente.setIdTratamiento(5);
        when(categoriaService.buscarPorId(1)).thenReturn(categoria);
        when(repo.findByNombreIgnoreCase("Peeling")).thenReturn(Optional.of(existente));

        assertThrows(ConflictoException.class, () -> service.guardar(nuevo("Peeling")));
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void guardarValidoPersiste() {
        Tratamiento t = nuevo("Hidratación");
        when(categoriaService.buscarPorId(1)).thenReturn(categoria);
        when(repo.findByNombreIgnoreCase("Hidratación")).thenReturn(Optional.empty());
        when(repo.saveAndFlush(t)).thenReturn(t);

        Tratamiento guardado = service.guardar(t);

        assertEquals("Hidratación", guardado.getNombre());
        assertEquals("Facial", guardado.getCategoria().getNombre());
    }

    @Test
    void desactivarMarcaActivoEnFalso() {
        Tratamiento t = nuevo("Peeling");
        t.setIdTratamiento(7);
        when(repo.findById(7)).thenReturn(Optional.of(t));
        when(repo.saveAndFlush(t)).thenReturn(t);

        assertFalse(service.desactivar(7).getActivo());
    }

    @Test
    void listarActivosUsaElRepositorio() {
        when(repo.findByActivoTrue()).thenReturn(List.of(nuevo("A"), nuevo("B")));
        assertEquals(2, service.listarActivos().size());
    }

    @Test
    void eliminarInexistenteLanzaNoEncontrado() {
        when(repo.findById(1)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(1));
        verify(repo, never()).deleteById(any());
    }
}
