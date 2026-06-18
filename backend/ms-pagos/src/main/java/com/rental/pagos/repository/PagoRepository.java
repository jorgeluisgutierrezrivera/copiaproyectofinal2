package com.rental.pagos.repository;

import com.rental.pagos.domain.entity.Pago;
import com.rental.pagos.domain.enums.EstadoPago;
import com.rental.pagos.domain.enums.TipoOrigenPago;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.UUID;

@ApplicationScoped
public class PagoRepository implements PanacheRepositoryBase<Pago, UUID> {

    public PanacheQuery<Pago> buscar(EstadoPago estado, UUID clienteId, TipoOrigenPago tipoOrigen, UUID referenciaId) {
        StringBuilder ql = new StringBuilder("1=1");
        Parameters params = new Parameters();
        if (estado != null) {
            ql.append(" and estado = :estado");
            params.and("estado", estado);
        }
        if (clienteId != null) {
            ql.append(" and clienteId = :cli");
            params.and("cli", clienteId);
        }
        if (tipoOrigen != null) {
            ql.append(" and tipoOrigen = :ori");
            params.and("ori", tipoOrigen);
        }
        if (referenciaId != null) {
            ql.append(" and referenciaId = :ref");
            params.and("ref", referenciaId);
        }
        return find(ql.toString(), Sort.by("createdAt").descending(), params);
    }
}
