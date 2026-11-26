package com.bellasoft.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/** Tabla `sesiones_tratamiento`. */
@Entity
@Table(name = "sesiones_tratamiento")
@Getter
@Setter
@NoArgsConstructor
public class SesionTratamiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSesion;

    @NotNull(message = "El tratamiento del paciente es obligatorio")
    @ManyToOne
    @JoinColumn(name = "id_paciente_tratamiento", nullable = false)
    private PacienteTratamiento pacienteTratamiento;

    /** Cita que originó la sesión (opcional). */
    @ManyToOne
    @JoinColumn(name = "id_cita")
    private Cita cita;

    @NotNull(message = "La fecha de la sesión es obligatoria")
    private LocalDateTime fecha;

    private String productosUtilizados;

    @Size(max = 100)
    private String zonaTratada;

    private String observaciones;

    @Size(max = 255)
    private String fotoAntesUrl;

    @Size(max = 255)
    private String fotoDespuesUrl;
}
