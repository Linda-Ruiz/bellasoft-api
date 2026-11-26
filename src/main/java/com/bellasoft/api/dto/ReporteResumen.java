package com.bellasoft.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Datos de la pantalla Reportes (tarjetas + ingresos por tratamiento + citas por estado). */
public record ReporteResumen(
        LocalDate desde,
        LocalDate hasta,
        BigDecimal ingresos,
        long facturasEmitidas,
        long citasAtendidas,
        long pacientesNuevos,
        List<IngresoTratamiento> ingresosPorTratamiento,
        Map<String, Long> citasPorEstado) {

    public record IngresoTratamiento(String tratamiento, BigDecimal ingresos) {
    }
}
