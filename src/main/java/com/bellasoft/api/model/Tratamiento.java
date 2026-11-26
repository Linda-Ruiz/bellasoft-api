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

/** Tabla `tratamientos`. */
@Entity
@Table(name = "tratamientos")
@Getter
@Setter
@NoArgsConstructor
public class Tratamiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTratamiento;

    @NotNull(message = "La categoría es obligatoria")
    @ManyToOne
    @JoinColumn(name = "id_categoria", nullable = false)
    private CategoriaTratamiento categoria;

    @NotBlank(message = "El nombre del tratamiento es obligatorio")
    @Size(max = 120)
    private String nombre;

    private String descripcion;

    @NotNull(message = "La duración es obligatoria")
    @Min(value = 5, message = "La duración mínima es de 5 minutos")
    private Integer duracionMinutos = 60;

    @NotNull(message = "El precio base es obligatorio")
    @DecimalMin(value = "0", message = "El precio no puede ser negativo")
    private BigDecimal precioBase = BigDecimal.ZERO;

    @NotNull
    @Min(value = 1, message = "Debe recomendar al menos 1 sesión")
    private Integer numeroSesionesRecomendadas = 1;

    private Boolean requiereConsentimiento = false;

    private Boolean activo = true;
}
