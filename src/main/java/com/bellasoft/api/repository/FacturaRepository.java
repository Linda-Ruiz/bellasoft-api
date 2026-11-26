package com.bellasoft.api.repository;

import com.bellasoft.api.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Capa de acceso a datos de Factura: Spring Data JPA genera la implementación. */
public interface FacturaRepository extends JpaRepository<Factura, Integer> {

    Optional<Factura> findByNumeroFactura(String numeroFactura);

    List<Factura> findByPacienteIdPacienteOrderByFechaEmisionDesc(Integer idPaciente);

    @Query("select sum(f.total) from Factura f where f.estadoPago <> 'Anulada' and f.fechaEmision between :desde and :hasta")
    BigDecimal sumarIngresos(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    long countByEstadoPagoNotAndFechaEmisionBetween(String estadoPago, LocalDateTime desde, LocalDateTime hasta);
}
