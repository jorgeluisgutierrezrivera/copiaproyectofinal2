package com.rental.clientes.repository;

import com.rental.clientes.domain.entity.Cliente;
import com.rental.clientes.domain.enums.EstadoCliente;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class ClienteRepository implements PanacheRepositoryBase<Cliente, UUID> {

    public Optional<Cliente> findByNroDocumento(String nro) {
        return find("nroDocumento", nro).firstResultOptional();
    }

    public boolean existsByNroDocumento(String nro) {
        return count("nroDocumento", nro) > 0;
    }

    public boolean existsByEmail(String email) {
        return email != null && count("email", email) > 0;
    }

    /** Búsqueda con filtros opcionales por estado y texto (nombre/apellido/nro_documento). */
    public PanacheQuery<Cliente> buscar(EstadoCliente estado, String q) {
        StringBuilder ql = new StringBuilder("1=1");
        Parameters params = new Parameters();
        if (estado != null) {
            ql.append(" and estado = :estado");
            params.and("estado", estado);
        }
        if (q != null && !q.isBlank()) {
            ql.append(" and (lower(nombre) like :q or lower(apellido) like :q or lower(nroDocumento) like :q)");
            params.and("q", "%" + q.toLowerCase() + "%");
        }
        return find(ql.toString(), Sort.by("apellido").and("nombre"), params);
    }
}
