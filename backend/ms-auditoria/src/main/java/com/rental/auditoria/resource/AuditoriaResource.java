package com.rental.auditoria.resource;

import com.rental.auditoria.dto.request.AuditoriaRequest;
import com.rental.auditoria.service.AuditoriaService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/v1/auditoria")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Auditoría", description = "Bitácora central de acciones del sistema")
public class AuditoriaResource {

    @Inject
    AuditoriaService service;

    @GET
    @RolesAllowed({"admin", "super_admin", "supervisor"})
    @Operation(summary = "Listar auditoría (paginado, filtros)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("tabla") String tabla,
            @QueryParam("usuarioId") UUID usuarioId,
            @QueryParam("accion") String accion,
            @QueryParam("registroId") UUID registroId,
            @QueryParam("desde") LocalDate desde,
            @QueryParam("hasta") LocalDate hasta) {
        return Response.ok(service.listar(page, size, tabla, usuarioId, accion, registroId, desde, hasta)).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "supervisor"})
    @Operation(summary = "Obtener una entrada de auditoría por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(service.obtener(id)).build();
    }

    @GET
    @Path("/registro/{tabla}/{registroId}")
    @RolesAllowed({"admin", "super_admin", "supervisor"})
    @Operation(summary = "Línea de tiempo de auditoría de un registro")
    public Response lineaDeTiempo(@PathParam("tabla") String tabla, @PathParam("registroId") UUID registroId) {
        return Response.ok(service.lineaDeTiempo(tabla, registroId)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Registrar una entrada de auditoría")
    public Response registrar(@Valid AuditoriaRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.registrar(req)).build();
    }
}
