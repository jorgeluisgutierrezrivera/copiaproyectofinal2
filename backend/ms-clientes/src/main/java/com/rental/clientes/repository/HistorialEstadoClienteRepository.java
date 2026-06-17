package com.rental.clientes.repository;

import com.rental.clientes.domain.entity.HistorialEstadoCliente;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class HistorialEstadoClienteRepository
        implements PanacheRepositoryBase<HistorialEstadoCliente, UUID> {

    public List<HistorialEstadoCliente> listByCliente(UUID clienteId) {
        return list("clienteId", Sort.by("createdAt").descending(), clienteId);
    }
}
