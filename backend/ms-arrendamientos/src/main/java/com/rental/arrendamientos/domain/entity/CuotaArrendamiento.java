package com.rental.arrendamientos.domain.entity;

import com.rental.arrendamientos.domain.enums.EstadoCuota;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "cuotas_arrendamiento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuotaArrendamiento extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "arrendamiento_id", nullable = false)
    private UUID arrendamientoId;

    @Column(nullable = false)
    private int mes;

    @Column(nullable = false)
    private int anio;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "monto_mora", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoMora;

    @Column(name = "dias_mora", nullable = false)
    private int diasMora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCuota estado;

    @Column(name = "pagada_at")
    private OffsetDateTime pagadaAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
        if (estado == null) {
            estado = EstadoCuota.pendiente;
        }
        if (montoMora == null) {
            montoMora = BigDecimal.ZERO;
        }
    }
}
