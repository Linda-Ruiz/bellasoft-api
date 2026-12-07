package com.bellasoft.api.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReporteResumenTest {

    @Test
    void exponeLosDatosDelReporte() {
        LocalDate d = LocalDate.of(2026, 7, 1);
        LocalDate h = LocalDate.of(2026, 7, 31);
        ReporteResumen r = new ReporteResumen(d, h, new BigDecimal("150000"), 3, 5, 2,
                List.of(new ReporteResumen.IngresoTratamiento("Limpieza facial", new BigDecimal("150000"))),
                Map.of("Atendida", 5L));

        assertEquals(d, r.getDesde());
        assertEquals(h, r.getHasta());
        assertEquals(new BigDecimal("150000"), r.getIngresos());
        assertEquals(3, r.getFacturasEmitidas());
        assertEquals(5, r.getCitasAtendidas());
        assertEquals(2, r.getPacientesNuevos());
        assertEquals("Limpieza facial", r.getIngresosPorTratamiento().get(0).getTratamiento());
        assertEquals(new BigDecimal("150000"), r.getIngresosPorTratamiento().get(0).getIngresos());
        assertEquals(5L, r.getCitasPorEstado().get("Atendida"));
    }
}
