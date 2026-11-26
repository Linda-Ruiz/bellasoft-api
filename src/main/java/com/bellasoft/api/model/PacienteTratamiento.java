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

/** Tabla `paciente_tratamiento`. */
@Entity
@Table(name = "paciente_tratamiento")
@Getter
@Setter
@NoArgsConstructor
public class PacienteTratamiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPacienteTratamiento;

    @NotNull(message = "El paciente es obligatorio")
    @ManyToOne
    @JoinColumn(name = "id_paciente", nullable = false)
    private Paciente paciente;

    @NotNull(message = "El tratamiento es obligatorio")
    @ManyToOne
    @JoinColumn(name = "id_tratamiento", nullable = false)
    private Tratamiento tratamiento;

    @NotNull(message = "El profesional es obligatorio")
    @ManyToOne
    @JoinColumn(name = "id_profesional", nullable = false)
    private Usuario profesional;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @NotNull
    @Min(value = 1, message = "Debe tener al menos 1 sesión")
    private Integer sesionesTotales = 1;

    @NotNull
    @Min(value = 0, message = "Las sesiones realizadas no pueden ser negativas")
    private Integer sesionesRealizadas = 0;

    @NotBlank
    @Pattern(regexp = "En curso|Finalizado|Cancelado", message = "Estado inválido (En curso, Finalizado, Cancelado)")
    private String estado = "En curso";

    private String notas;
}
