package com.rental.arrendamientos.client;

import com.rental.arrendamientos.client.dto.ConfigRef;
import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "ms-config")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/config")
public interface MsConfigClient {

    @GET
    @Path("/{clave}")
    @Produces(MediaType.APPLICATION_JSON)
    ConfigRef obtener(@PathParam("clave") String clave);
}
