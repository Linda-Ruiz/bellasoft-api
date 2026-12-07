package com.bellasoft.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.bellasoft.api.dto.ReporteResumen;
import com.bellasoft.api.exception.ReglaNegocioException;
import com.bellasoft.api.repository.CitaRepository;
import com.bellasoft.api.repository.FacturaDetalleRepository;
import com.bellasoft.api.repository.FacturaRepository;
import com.bellasoft.api.repository.PacienteRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private FacturaRepository facturaRepository;
    @Mock
    private FacturaDetalleRepository detalleRepository;
    @Mock
    private CitaRepository citaRepository;
    @Mock
    private PacienteRepository pacienteRepository;

    private ReporteService service;

    @BeforeEach
    void preparar() {
        service = new ReporteService(facturaRepository, detalleRepository, citaRepository, pacienteRepository);
    }

    @Test
    void hastaAnteriorADesdeLanzaReglaNegocio() {
        assertThrows(ReglaNegocioException.class,
                () -> service.resumen(LocalDate.of(2026, 7, 31), LocalDate.of(2026, 7, 1)));
    }

    @Test
    void resumenArmaTarjetasYTablas() {
        LocalDate d = LocalDate.of(2026, 7, 1);
        LocalDate h = LocalDate.of(2026, 7, 31);
        List<Object[]> porTratamiento = new ArrayList<>();
        porTratamiento.add(new Object[] {"Limpieza facial", new BigDecimal("200000")});
        List<Object[]> porEstado = new ArrayList<>();
        porEstado.add(new Object[] {"Atendida", 4L});

        when(facturaRepository.sumarIngresos(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("200000"));
        when(facturaRepository.countByEstadoPagoNotAndFechaEmisionBetween(anyString(), any(LocalDateTime.class),
                any(LocalDateTime.class))).thenReturn(2L);
        when(citaRepository.countByEstadoAndFechaBetween("Atendida", d, h)).thenReturn(4L);
        when(pacienteRepository.countByFechaRegistroBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(1L);
        when(detalleRepository.ingresosPorTratamiento(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(porTratamiento);
        when(citaRepository.contarPorEstado(d, h)).thenReturn(porEstado);

        ReporteResumen r = service.resumen(d, h);

        assertEquals(new BigDecimal("200000"), r.getIngresos());
        assertEquals(2, r.getFacturasEmitidas());
        assertEquals(4, r.getCitasAtendidas());
        assertEquals(1, r.getPacientesNuevos());
        assertEquals("Limpieza facial", r.getIngresosPorTratamiento().get(0).getTratamiento());
        assertEquals(4L, r.getCitasPorEstado().get("Atendida"));
    }

    @Test
    void sinIngresosDevuelveCero() {
        LocalDate d = LocalDate.of(2026, 7, 1);
        LocalDate h = LocalDate.of(2026, 7, 31);
        when(facturaRepository.sumarIngresos(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(null);
        when(detalleRepository.ingresosPorTratamiento(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(new ArrayList<>());
        when(citaRepository.contarPorEstado(d, h)).thenReturn(new ArrayList<>());

        ReporteResumen r = service.resumen(d, h);

        assertEquals(BigDecimal.ZERO, r.getIngresos());
        assertEquals(0, r.getCitasPorEstado().size());
    }
}
