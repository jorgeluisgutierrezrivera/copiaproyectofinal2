package com.rental.vehiculos.domain.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "categorias_vehiculo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaVehiculo extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, length = 80, unique = true)
    private String nombre;

    @Column(columnDefinition = "text")
    private String descripcion;

    @Column(name = "precio_dia", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioDia;

    @Column(name = "precio_semana", precision = 10, scale = 2)
    private BigDecimal precioSemana;

    @Column(name = "precio_mes", precision = 10, scale = 2)
    private BigDecimal precioMes;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal deposito;

    @Column(name = "km_libre_dia", nullable = false)
    private int kmLibreDia;

    @Column(name = "costo_km_extra", nullable = false, precision = 8, scale = 2)
    private BigDecimal costoKmExtra;

    @Column(name = "pasajeros_max", nullable = false)
    private int pasajerosMax;

    @Column(nullable = false)
    private boolean activo;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
        if (deposito == null) {
            deposito = BigDecimal.ZERO;
        }
        if (costoKmExtra == null) {
            costoKmExtra = BigDecimal.ZERO;
        }
    }
}
