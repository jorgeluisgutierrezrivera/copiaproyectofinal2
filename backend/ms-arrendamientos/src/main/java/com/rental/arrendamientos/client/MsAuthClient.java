package com.rental.arrendamientos.client;

import com.rental.arrendamientos.client.dto.UsuarioRef;
import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "ms-auth")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/auth/usuarios")
public interface MsAuthClient {

    @GET
    @Path("/me")
    @Produces(MediaType.APPLICATION_JSON)
    UsuarioRef me();
}
