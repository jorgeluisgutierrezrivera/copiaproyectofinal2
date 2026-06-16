package com.rental.config.resource;

import com.rental.config.dto.request.ConfiguracionRequest;
import com.rental.config.dto.request.ConfiguracionUpdateRequest;
import com.rental.config.service.ConfigService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/v1/config")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Configuración", description = "Parámetros de negocio del sistema")
public class ConfigResource {

    @Inject
    ConfigService service;

    @GET
    @Operation(summary = "Listar parámetros de configuración (paginado)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        return Response.ok(service.listar(page, size)).build();
    }

    @GET
    @Path("/{clave}")
    @Operation(summary = "Obtener un parámetro por su clave")
    public Response obtener(@PathParam("clave") String clave) {
        return Response.ok(service.obtener(clave)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Crear un parámetro de configuración")
    public Response crear(@Valid ConfiguracionRequest request) {
        return Response.status(Response.Status.CREATED)
                .entity(service.crear(request))
                .build();
    }

    @PUT
    @Path("/{clave}")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Actualizar el valor de un parámetro")
    public Response actualizar(
            @PathParam("clave") String clave,
            @Valid ConfiguracionUpdateRequest request) {
        return Response.ok(service.actualizar(clave, request)).build();
    }
}
