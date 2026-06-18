package com.rental.arrendamientos.client;

import com.rental.arrendamientos.client.dto.EstadoBody;
import com.rental.arrendamientos.client.dto.InmuebleRef;
import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "ms-inmuebles")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/inmuebles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MsInmueblesClient {

    @GET
    @Path("/{id}")
    InmuebleRef obtener(@PathParam("id") UUID id);

    @PATCH
    @Path("/{id}/estado")
    InmuebleRef cambiarEstado(@PathParam("id") UUID id, EstadoBody body);
}
