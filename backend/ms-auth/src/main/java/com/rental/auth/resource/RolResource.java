package com.rental.auth.resource;

import com.rental.auth.service.RolService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/v1/auth/roles")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Roles", description = "Roles y sus permisos")
public class RolResource {

    @Inject
    RolService service;

    @GET
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Listar roles con sus permisos")
    public Response listar() {
        return Response.ok(service.listar()).build();
    }
}
