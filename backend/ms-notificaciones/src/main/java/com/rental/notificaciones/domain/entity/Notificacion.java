package com.rental.notificaciones.domain.entity;

import com.rental.notificaciones.domain.enums.CanalNotif;
import com.rental.notificaciones.domain.enums.EstadoNotif;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "notificaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notificacion extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CanalNotif canal;

    @Column(name = "tipo_origen", length = 30)
    private String tipoOrigen;

    @Column(name = "referencia_id")
    private UUID referenciaId;

    @Column(length = 200)
    private String asunto;

    @Column(nullable = false, columnDefinition = "text")
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoNotif estado;

    @Column(nullable = false)
    private int intentos;

    @Column(name = "enviado_at")
    private OffsetDateTime enviadoAt;

    @Column(name = "error_detalle", columnDefinition = "text")
    private String errorDetalle;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
        if (estado == null) {
            estado = EstadoNotif.pendiente;
        }
    }
}
