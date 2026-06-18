package com.rental.arrendamientos.domain.entity;

import com.rental.arrendamientos.domain.enums.TipoInspeccion;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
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
@Table(name = "inspecciones_inmueble")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InspeccionInmueble extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "arrendamiento_id", nullable = false)
    private UUID arrendamientoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoInspeccion tipo;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(columnDefinition = "text")
    private String descripcion;

    @Column(name = "condicion_general", length = 30)
    private String condicionGeneral;

    @Column(name = "fotos_url", columnDefinition = "text")
    private String fotosUrl;

    @Column(columnDefinition = "text")
    private String observaciones;

    @Column(name = "realizado_por")
    private UUID realizadoPor;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
