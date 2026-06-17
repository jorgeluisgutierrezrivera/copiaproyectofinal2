package com.rental.vehiculos.repository;

import com.rental.vehiculos.domain.entity.Vehiculo;
import com.rental.vehiculos.domain.enums.EstadoVehiculo;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.UUID;

@ApplicationScoped
public class VehiculoRepository implements PanacheRepositoryBase<Vehiculo, UUID> {

    public boolean existsByPlaca(String placa) {
        return count("placa", placa) > 0;
    }

    public boolean existsByNroChasis(String nroChasis) {
        return nroChasis != null && count("nroChasis", nroChasis) > 0;
    }

    public boolean existeCategoriaUsada(UUID categoriaId) {
        return count("categoriaId", categoriaId) > 0;
    }

    public PanacheQuery<Vehiculo> buscar(EstadoVehiculo estado, UUID categoriaId, String q) {
        StringBuilder ql = new StringBuilder("1=1");
        Parameters params = new Parameters();
        if (estado != null) {
            ql.append(" and estado = :estado");
            params.and("estado", estado);
        }
        if (categoriaId != null) {
            ql.append(" and categoriaId = :cat");
            params.and("cat", categoriaId);
        }
        if (q != null && !q.isBlank()) {
            ql.append(" and (lower(marca) like :q or lower(modelo) like :q or lower(placa) like :q)");
            params.and("q", "%" + q.toLowerCase() + "%");
        }
        return find(ql.toString(), Sort.by("marca").and("modelo"), params);
    }
}
