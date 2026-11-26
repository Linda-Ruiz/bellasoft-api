package com.bellasoft.api.service;

import com.bellasoft.api.dto.ReporteResumen;
import com.bellasoft.api.exception.ReglaNegocioException;
import com.bellasoft.api.repository.CitaRepository;
import com.bellasoft.api.repository.FacturaDetalleRepository;
import com.bellasoft.api.repository.FacturaRepository;
import com.bellasoft.api.repository.PacienteRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cálculos de la pantalla Reportes. Si no se envían fechas usa el mes actual. */
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final FacturaRepository facturaRepository;
    private final FacturaDetalleRepository detalleRepository;
    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;

    @Transactional(readOnly = true)
    public ReporteResumen resumen(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        LocalDate d = desde != null ? desde : hoy.withDayOfMonth(1);
        LocalDate h = hasta != null ? hasta : hoy;
        if (h.isBefore(d)) {
            throw new ReglaNegocioException("La fecha 'hasta' no puede ser anterior a 'desde'.");
        }
        LocalDateTime ini = d.atStartOfDay();
        LocalDateTime fin = h.atTime(LocalTime.MAX);

        BigDecimal ingresos = facturaRepository.sumarIngresos(ini, fin);
        long facturas = facturaRepository.countByEstadoPagoNotAndFechaEmisionBetween("Anulada", ini, fin);
        long atendidas = citaRepository.countByEstadoAndFechaBetween("Atendida", d, h);
        long nuevos = pacienteRepository.countByFechaRegistroBetween(ini, fin);

        List<ReporteResumen.IngresoTratamiento> porTratamiento = detalleRepository.ingresosPorTratamiento(ini, fin)
                .stream()
                .map(f -> new ReporteResumen.IngresoTratamiento((String) f[0], (BigDecimal) f[1]))
                .toList();

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (Object[] fila : citaRepository.contarPorEstado(d, h)) {
            porEstado.put((String) fila[0], (Long) fila[1]);
        }
        return new ReporteResumen(d, h, ingresos == null ? BigDecimal.ZERO : ingresos,
                facturas, atendidas, nuevos, porTratamiento, porEstado);
    }
}
