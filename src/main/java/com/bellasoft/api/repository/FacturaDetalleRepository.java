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

/** Capa de acceso a datos de FacturaDetalle: Spring Data JPA genera la implementación. */
public interface FacturaDetalleRepository extends JpaRepository<FacturaDetalle, Integer> {

    List<FacturaDetalle> findByFacturaIdFactura(Integer idFactura);

    @Query("select d.tratamiento.nombre, sum(d.subtotal) from FacturaDetalle d "
            + "where d.factura.estadoPago <> 'Anulada' and d.factura.fechaEmision between :desde and :hasta "
            + "group by d.tratamiento.nombre order by sum(d.subtotal) desc")
    List<Object[]> ingresosPorTratamiento(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
