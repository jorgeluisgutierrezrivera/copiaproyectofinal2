package com.rental.arrendamientos.client;

import com.rental.arrendamientos.client.dto.ClienteRef;
import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "ms-clientes")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/clientes")
public interface MsClientesClient {

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    ClienteRef obtener(@PathParam("id") UUID id);
}
