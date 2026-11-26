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

/** Tabla `pacientes`. */
@Entity
@Table(name = "pacientes")
@Getter
@Setter
@NoArgsConstructor
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPaciente;

    @NotBlank(message = "El tipo de documento es obligatorio")
    @Pattern(regexp = "CC|TI|CE|PA|RC", message = "Tipo de documento inválido (CC, TI, CE, PA, RC)")
    private String tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 20)
    private String numeroDocumento;

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100)
    private String apellidos;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    private LocalDate fechaNacimiento;

    @Pattern(regexp = "Femenino|Masculino|Otro", message = "Sexo inválido (Femenino, Masculino, Otro)")
    private String sexo;

    @Size(max = 20)
    private String telefono;

    @Email(message = "El correo no es válido")
    @Size(max = 120)
    private String email;

    @Size(max = 150)
    private String direccion;

    @Size(max = 80)
    private String ciudad;

    @Size(max = 100)
    private String contactoEmergenciaNombre;

    @Size(max = 20)
    private String contactoEmergenciaTelefono;

    @NotBlank
    @Pattern(regexp = "Activo|Inactivo", message = "Estado inválido (Activo, Inactivo)")
    private String estado = "Activo";

    private String observaciones;

    private Boolean aceptaTratamientoDatos = false;

    @Column(updatable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime fechaRegistro;

    /** Usuario que registró al paciente (opcional). */
    @ManyToOne
    @JoinColumn(name = "created_by")
    private Usuario createdBy;

    @PrePersist
    void antesDeGuardar() {
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
    }

    /** La edad no se guarda: se calcula desde la fecha de nacimiento (igual que calcularEdad() del JS). */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Integer getEdad() {
        return fechaNacimiento == null ? null : Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }
}
