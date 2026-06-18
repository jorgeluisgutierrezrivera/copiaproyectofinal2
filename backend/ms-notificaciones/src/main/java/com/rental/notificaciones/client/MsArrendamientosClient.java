package com.rental.notificaciones.client;

import com.rental.notificaciones.client.dto.CuotaRef;
import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "ms-arrendamientos")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/arrendamientos")
public interface MsArrendamientosClient {

    @GET
    @Path("/{id}/cuotas")
    @Produces(MediaType.APPLICATION_JSON)
    List<CuotaRef> listarCuotas(@PathParam("id") UUID id);
}
