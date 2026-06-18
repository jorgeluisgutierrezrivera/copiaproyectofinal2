package com.rental.arrendamientos.domain.entity;

import com.rental.arrendamientos.domain.enums.EstadoArrend;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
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
@Table(name = "arrendamientos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Arrendamiento extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "inmueble_id", nullable = false)
    private UUID inmuebleId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "canon_mensual", nullable = false, precision = 12, scale = 2)
    private BigDecimal canonMensual;

    @Column(name = "deposito_pagado", nullable = false, precision = 12, scale = 2)
    private BigDecimal depositoPagado;

    @Column(name = "dia_cobro", nullable = false)
    private int diaCobro;

    @Column(name = "incremento_anual", nullable = false, precision = 5, scale = 2)
    private BigDecimal incrementoAnual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoArrend estado;

    @Column(name = "motivo_fin", columnDefinition = "text")
    private String motivoFin;

    @Column(columnDefinition = "text")
    private String observaciones;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (estado == null) {
            estado = EstadoArrend.activo;
        }
        if (depositoPagado == null) {
            depositoPagado = BigDecimal.ZERO;
        }
        if (incrementoAnual == null) {
            incrementoAnual = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
