package com.rental.alquileres.domain.entity;

import com.rental.alquileres.domain.enums.EstadoAlquilerV;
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
@Table(name = "alquileres_vehiculo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlquilerVehiculo extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "vehiculo_id", nullable = false)
    private UUID vehiculoId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin_prevista", nullable = false)
    private LocalDate fechaFinPrevista;

    @Column(name = "fecha_fin_real")
    private LocalDate fechaFinReal;

    @Column(name = "precio_dia", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioDia;

    @Column(name = "deposito_cobrado", nullable = false, precision = 10, scale = 2)
    private BigDecimal depositoCobrado;

    @Column(name = "total_estimado", precision = 12, scale = 2)
    private BigDecimal totalEstimado;

    @Column(name = "total_final", precision = 12, scale = 2)
    private BigDecimal totalFinal;

    @Column(name = "km_salida", nullable = false)
    private int kmSalida;

    @Column(name = "km_retorno")
    private Integer kmRetorno;

    @Column(name = "combustible_salida", precision = 4, scale = 2)
    private BigDecimal combustibleSalida;

    @Column(name = "combustible_retorno", precision = 4, scale = 2)
    private BigDecimal combustibleRetorno;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoAlquilerV estado;

    @Column(name = "lugar_entrega", length = 200)
    private String lugarEntrega;

    @Column(name = "lugar_devolucion", length = 200)
    private String lugarDevolucion;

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
            estado = EstadoAlquilerV.reservado;
        }
        if (depositoCobrado == null) {
            depositoCobrado = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
