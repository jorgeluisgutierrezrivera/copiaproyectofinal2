package com.rental.clientes.client;

import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Cliente REST hacia ms-auth. El filtro AccessTokenRequestReactiveFilter propaga
 * el JWT del request entrante para que ms-auth resuelva el usuario autenticado.
 */
@RegisterRestClient(configKey = "ms-auth")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/auth/usuarios")
public interface MsAuthClient {

    @GET
    @Path("/me")
    @Produces(MediaType.APPLICATION_JSON)
    UsuarioRef me();
}
