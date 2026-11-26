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

/** Capa de acceso a datos de Paciente: Spring Data JPA genera la implementación. */
public interface PacienteRepository extends JpaRepository<Paciente, Integer> {

    Optional<Paciente> findByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);

    @Query("select p from Paciente p where lower(concat(p.nombres, ' ', p.apellidos)) like lower(concat('%', :texto, '%')) "
            + "or p.numeroDocumento like concat('%', :texto, '%') order by p.apellidos, p.nombres")
    List<Paciente> buscar(@Param("texto") String texto);

    long countByFechaRegistroBetween(LocalDateTime desde, LocalDateTime hasta);
}
