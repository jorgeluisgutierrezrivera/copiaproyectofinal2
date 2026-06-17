package com.rental.alquileres.client;

import com.rental.alquileres.client.dto.CategoriaRef;
import com.rental.alquileres.client.dto.EstadoBody;
import com.rental.alquileres.client.dto.KilometrajeBody;
import com.rental.alquileres.client.dto.VehiculoRef;
import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "ms-vehiculos")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/vehiculos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MsVehiculosClient {

    @GET
    @Path("/{id}")
    VehiculoRef obtener(@PathParam("id") UUID id);

    @GET
    @Path("/categorias")
    List<CategoriaRef> listarCategorias();

    @PATCH
    @Path("/{id}/estado")
    VehiculoRef cambiarEstado(@PathParam("id") UUID id, EstadoBody body);

    @PATCH
    @Path("/{id}/kilometraje")
    VehiculoRef cambiarKilometraje(@PathParam("id") UUID id, KilometrajeBody body);
}
