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

/** Capa de acceso a datos de Pago: Spring Data JPA genera la implementación. */
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    List<Pago> findByFacturaIdFactura(Integer idFactura);

    @Query("select sum(p.monto) from Pago p where p.factura.idFactura = :idFactura")
    BigDecimal sumarPorFactura(@Param("idFactura") Integer idFactura);
}
