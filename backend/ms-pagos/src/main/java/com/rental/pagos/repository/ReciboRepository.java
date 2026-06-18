package com.rental.pagos.repository;

import com.rental.pagos.domain.entity.Recibo;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ReciboRepository implements PanacheRepositoryBase<Recibo, UUID> {

    public Optional<Recibo> findByPago(UUID pagoId) {
        return find("pagoId", pagoId).firstResultOptional();
    }
}
