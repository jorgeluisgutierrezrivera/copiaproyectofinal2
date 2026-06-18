package com.rental.dashboard.client;

import com.rental.dashboard.client.dto.PageRef;
import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "ms-arrendamientos")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/arrendamientos")
public interface MsArrendamientosClient {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    PageRef listar(@QueryParam("estado") String estado, @QueryParam("size") int size);
}
