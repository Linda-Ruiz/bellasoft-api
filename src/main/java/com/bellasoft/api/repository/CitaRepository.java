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

/** Capa de acceso a datos de Cita: Spring Data JPA genera la implementación. */
public interface CitaRepository extends JpaRepository<Cita, Integer> {

    List<Cita> findByFechaOrderByHoraInicio(LocalDate fecha);

    /** Cuenta citas del mismo profesional, mismo día, que se solapan con [inicio, fin) (ignora las canceladas). */
    @Query("select count(c) from Cita c where c.profesional.idUsuario = :idProfesional and c.fecha = :fecha "
            + "and c.estado <> 'Cancelada' and c.horaInicio < :fin and c.horaFin > :inicio and c.idCita <> :excluirId")
    long contarCruces(@Param("idProfesional") Integer idProfesional, @Param("fecha") LocalDate fecha,
                      @Param("inicio") LocalTime inicio, @Param("fin") LocalTime fin,
                      @Param("excluirId") Integer excluirId);

    long countByEstadoAndFechaBetween(String estado, LocalDate desde, LocalDate hasta);

    @Query("select c.estado, count(c) from Cita c where c.fecha between :desde and :hasta group by c.estado")
    List<Object[]> contarPorEstado(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
