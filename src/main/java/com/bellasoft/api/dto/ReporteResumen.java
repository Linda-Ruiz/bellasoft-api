package com.bellasoft.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Datos de la pantalla Reportes (tarjetas + ingresos por tratamiento + citas por estado).
 * Es una clase normal (no un record) para compilar con cualquier JDK/IDE configurado
 * con un nivel de lenguaje anterior a Java 16. El JSON resultante es el mismo.
 */
public class ReporteResumen {

    private final LocalDate desde;
    private final LocalDate hasta;
    private final BigDecimal ingresos;
    private final long facturasEmitidas;
    private final long citasAtendidas;
    private final long pacientesNuevos;
    private final List<IngresoTratamiento> ingresosPorTratamiento;
    private final Map<String, Long> citasPorEstado;

    public ReporteResumen(LocalDate desde, LocalDate hasta, BigDecimal ingresos, long facturasEmitidas,
                          long citasAtendidas, long pacientesNuevos,
                          List<IngresoTratamiento> ingresosPorTratamiento, Map<String, Long> citasPorEstado) {
        this.desde = desde;
        this.hasta = hasta;
        this.ingresos = ingresos;
        this.facturasEmitidas = facturasEmitidas;
        this.citasAtendidas = citasAtendidas;
        this.pacientesNuevos = pacientesNuevos;
        this.ingresosPorTratamiento = ingresosPorTratamiento;
        this.citasPorEstado = citasPorEstado;
    }

    public LocalDate getDesde() {
        return desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public BigDecimal getIngresos() {
        return ingresos;
    }

    public long getFacturasEmitidas() {
        return facturasEmitidas;
    }

    public long getCitasAtendidas() {
        return citasAtendidas;
    }

    public long getPacientesNuevos() {
        return pacientesNuevos;
    }

    public List<IngresoTratamiento> getIngresosPorTratamiento() {
        return ingresosPorTratamiento;
    }

    public Map<String, Long> getCitasPorEstado() {
        return citasPorEstado;
    }

    /** Ingresos acumulados de un tratamiento. */
    public static class IngresoTratamiento {

        private final String tratamiento;
        private final BigDecimal ingresos;

        public IngresoTratamiento(String tratamiento, BigDecimal ingresos) {
            this.tratamiento = tratamiento;
            this.ingresos = ingresos;
        }

        public String getTratamiento() {
            return tratamiento;
        }

        public BigDecimal getIngresos() {
            return ingresos;
        }
    }
}
