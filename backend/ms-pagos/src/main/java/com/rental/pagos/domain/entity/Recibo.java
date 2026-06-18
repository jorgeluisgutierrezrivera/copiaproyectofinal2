package com.rental.pagos.domain.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "recibos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recibo extends PanacheEntityBase {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "pago_id", nullable = false, unique = true)
    private UUID pagoId;

    @Column(name = "nro_recibo", nullable = false, length = 40, unique = true)
    private String nroRecibo;

    @Column(name = "pdf_url", columnDefinition = "text")
    private String pdfUrl;

    @Column(name = "emitido_por")
    private UUID emitidoPor;

    @Column(name = "emitido_at", nullable = false)
    private OffsetDateTime emitidoAt;

    @PrePersist
    void prePersist() {
        if (emitidoAt == null) {
            emitidoAt = OffsetDateTime.now();
        }
    }
}
