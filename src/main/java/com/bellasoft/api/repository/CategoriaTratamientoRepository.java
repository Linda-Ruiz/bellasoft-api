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

/** Capa de acceso a datos de CategoriaTratamiento: Spring Data JPA genera la implementación. */
public interface CategoriaTratamientoRepository extends JpaRepository<CategoriaTratamiento, Integer> {

    Optional<CategoriaTratamiento> findByNombreIgnoreCase(String nombre);
}
