package com.rental.dashboard.resource;

import com.rental.dashboard.service.DashboardService;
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

@Path("/api/v1/dashboard")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Dashboard", description = "Indicadores agregados del negocio (reportes:ver)")
public class DashboardResource {

    @Inject
    DashboardService service;

    @GET
    @Path("/resumen")
    @RolesAllowed({"admin", "super_admin", "supervisor"})
    @Operation(summary = "Resumen de KPIs agregados de todos los dominios")
    public Response resumen() {
        return Response.ok(service.resumen()).build();
    }
}
