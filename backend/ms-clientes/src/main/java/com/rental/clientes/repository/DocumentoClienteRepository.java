package com.rental.clientes.repository;

import com.rental.clientes.domain.entity.DocumentoCliente;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class DocumentoClienteRepository implements PanacheRepositoryBase<DocumentoCliente, UUID> {

    public List<DocumentoCliente> listByCliente(UUID clienteId) {
        return list("clienteId", Sort.by("createdAt").descending(), clienteId);
    }
}
