package com.bellasoft.api.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bellasoft.api.exception.ConflictoException;
import com.bellasoft.api.exception.GlobalExceptionHandler;
import com.bellasoft.api.exception.RecursoNoEncontradoException;
import com.bellasoft.api.model.Tratamiento;
import com.bellasoft.api.service.TratamientoService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Prueba HTTP de la capa REST sin base de datos: servicio simulado + GlobalExceptionHandler real. */
@ExtendWith(MockitoExtension.class)
class TratamientoControllerTest {

    @Mock
    private TratamientoService service;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.standaloneSetup(new TratamientoController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static final String JSON_VALIDO = "{\"categoria\":{\"idCategoria\":1},\"nombre\":\"Peeling\","
            + "\"duracionMinutos\":45,\"precioBase\":90000,\"numeroSesionesRecomendadas\":3}";

    @Test
    void listarDevuelve200() throws Exception {
        Tratamiento t = new Tratamiento();
        t.setNombre("Peeling");
        when(service.listar()).thenReturn(List.of(t));

        mvc.perform(get("/api/tratamientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Peeling"));
    }

    @Test
    void obtenerInexistenteDevuelve404ConFormatoApiError() throws Exception {
        when(service.buscarPorId(9999)).thenThrow(new RecursoNoEncontradoException("No existe Tratamiento con id 9999"));

        mvc.perform(get("/api/tratamientos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.mensaje").value("No existe Tratamiento con id 9999"));
    }

    @Test
    void crearValidoDevuelve201() throws Exception {
        Tratamiento creado = new Tratamiento();
        creado.setIdTratamiento(10);
        creado.setNombre("Peeling");
        when(service.guardar(org.mockito.ArgumentMatchers.any(Tratamiento.class))).thenReturn(creado);

        mvc.perform(post("/api/tratamientos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idTratamiento").value(10));
    }

    @Test
    void crearConDuracionMenorACincoDevuelve400() throws Exception {
        String malo = "{\"categoria\":{\"idCategoria\":1},\"nombre\":\"Peeling\",\"duracionMinutos\":3,"
                + "\"precioBase\":90000,\"numeroSesionesRecomendadas\":1}";

        mvc.perform(post("/api/tratamientos").contentType(MediaType.APPLICATION_JSON).content(malo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400));
    }

    @Test
    void crearNombreRepetidoDevuelve409() throws Exception {
        when(service.guardar(org.mockito.ArgumentMatchers.any(Tratamiento.class)))
                .thenThrow(new ConflictoException("Ya existe un tratamiento con ese nombre"));

        mvc.perform(post("/api/tratamientos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.estado").value(409));
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        doNothing().when(service).eliminar(3);
        mvc.perform(delete("/api/tratamientos/3")).andExpect(status().isNoContent());
    }

    @Test
    void jsonMalformadoDevuelve400() throws Exception {
        mvc.perform(post("/api/tratamientos").contentType(MediaType.APPLICATION_JSON).content("{no es json"))
                .andExpect(status().isBadRequest());
    }
}
