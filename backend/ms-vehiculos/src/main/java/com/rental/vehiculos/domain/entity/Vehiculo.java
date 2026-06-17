package com.rental.vehiculos.domain.entity;

import com.rental.vehiculos.domain.enums.EstadoVehiculo;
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
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "vehiculos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehiculo extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "categoria_id", nullable = false)
    private UUID categoriaId;

    @Column(nullable = false, length = 60)
    private String marca;

    @Column(nullable = false, length = 60)
    private String modelo;

    @Column(nullable = false)
    private short anio;

    @Column(nullable = false, length = 20, unique = true)
    private String placa;

    @Column(length = 40)
    private String color;

    @Column(name = "nro_chasis", length = 60, unique = true)
    private String nroChasis;

    @Column(name = "nro_motor", length = 60)
    private String nroMotor;

    @Column(name = "tipo_combustible", length = 30)
    private String tipoCombustible;

    @Column(name = "capacidad_tanque", precision = 6, scale = 2)
    private BigDecimal capacidadTanque;

    @Column(name = "kilometraje_actual", nullable = false)
    private int kilometrajeActual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVehiculo estado;

    @Column(name = "imagen_principal_url", columnDefinition = "text")
    private String imagenPrincipalUrl;

    @Column(name = "ubicacion_actual", length = 200)
    private String ubicacionActual;

    @Column(columnDefinition = "text")
    private String notas;

    @Column(nullable = false)
    private boolean activo;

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
            estado = EstadoVehiculo.disponible;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
