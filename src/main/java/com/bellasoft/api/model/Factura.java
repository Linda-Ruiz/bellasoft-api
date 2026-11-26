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

/** Tabla `facturas`. */
@Entity
@Table(name = "facturas")
@Getter
@Setter
@NoArgsConstructor
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idFactura;

    @NotBlank(message = "El número de factura es obligatorio")
    @Size(max = 20)
    private String numeroFactura;

    @NotNull(message = "El paciente es obligatorio")
    @ManyToOne
    @JoinColumn(name = "id_paciente", nullable = false)
    private Paciente paciente;

    private LocalDateTime fechaEmision;

    @NotNull
    @DecimalMin(value = "0", message = "El subtotal no puede ser negativo")
    private BigDecimal subtotal = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0", message = "El descuento no puede ser negativo")
    private BigDecimal descuento = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0", message = "El impuesto no puede ser negativo")
    private BigDecimal impuesto = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0", message = "El total no puede ser negativo")
    private BigDecimal total = BigDecimal.ZERO;

    @NotBlank
    @Pattern(regexp = "Pendiente|Parcial|Pagada|Anulada", message = "Estado inválido (Pendiente, Parcial, Pagada, Anulada)")
    private String estadoPago = "Pendiente";

    @ManyToOne
    @JoinColumn(name = "created_by")
    private Usuario createdBy;

    @PrePersist
    void antesDeGuardar() {
        if (fechaEmision == null) {
            fechaEmision = LocalDateTime.now();
        }
    }
}
