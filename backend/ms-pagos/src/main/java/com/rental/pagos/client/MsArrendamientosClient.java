package com.rental.pagos.client;

import com.rental.pagos.client.dto.CuotaRef;
import io.quarkus.oidc.token.propagation.reactive.AccessTokenRequestReactiveFilter;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.UUID;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "ms-arrendamientos")
@RegisterProvider(AccessTokenRequestReactiveFilter.class)
@Path("/api/v1/arrendamientos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MsArrendamientosClient {

    @PATCH
    @Path("/cuotas/{id}/pagar")
    CuotaRef pagarCuota(@PathParam("id") UUID id);
}
