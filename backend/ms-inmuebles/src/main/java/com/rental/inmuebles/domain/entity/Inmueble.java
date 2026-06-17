package com.rental.inmuebles.domain.entity;

import com.rental.inmuebles.domain.enums.EstadoInmueble;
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
@Table(name = "inmuebles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inmueble extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "tipo_id", nullable = false)
    private UUID tipoId;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "text")
    private String descripcion;

    @Column(nullable = false, columnDefinition = "text")
    private String direccion;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Column(length = 100)
    private String departamento;

    @Column(nullable = false, length = 100)
    private String pais;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitud;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitud;

    @Column(name = "area_m2", precision = 8, scale = 2)
    private BigDecimal areaM2;

    @Column(nullable = false)
    private int habitaciones;

    @Column(nullable = false)
    private int banos;

    @Column(name = "medios_banos", nullable = false)
    private int mediosBanos;

    @Column(nullable = false)
    private int parqueos;

    @Column(nullable = false)
    private int pisos;

    @Column(nullable = false)
    private boolean amoblado;

    @Column(name = "precio_mes", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioMes;

    @Column(name = "deposito_garantia", nullable = false, precision = 12, scale = 2)
    private BigDecimal depositoGarantia;

    @Column(name = "meses_deposito", nullable = false)
    private int mesesDeposito;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoInmueble estado;

    @Column(name = "imagen_principal_url", columnDefinition = "text")
    private String imagenPrincipalUrl;

    @Column(name = "notas_internas", columnDefinition = "text")
    private String notasInternas;

    @Column(name = "propietario_nombre", length = 200)
    private String propietarioNombre;

    @Column(name = "propietario_contacto", length = 200)
    private String propietarioContacto;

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
            estado = EstadoInmueble.disponible;
        }
        if (pais == null || pais.isBlank()) {
            pais = "Bolivia";
        }
        if (depositoGarantia == null) {
            depositoGarantia = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
