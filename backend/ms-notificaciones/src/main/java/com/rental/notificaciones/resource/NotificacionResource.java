package com.rental.notificaciones.resource;

import com.rental.notificaciones.domain.enums.CanalNotif;
import com.rental.notificaciones.domain.enums.EstadoNotif;
import com.rental.notificaciones.dto.request.NotificacionRequest;
import com.rental.notificaciones.dto.request.RecordatorioRequest;
import com.rental.notificaciones.service.NotificacionService;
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
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/v1/notificaciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Notificaciones", description = "Avisos a clientes (envío simulado)")
public class NotificacionResource {

    @Inject
    NotificacionService service;

    @GET
    @RolesAllowed({"admin", "super_admin", "supervisor", "agente_cobranzas"})
    @Operation(summary = "Listar notificaciones (paginado, filtros)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("estado") EstadoNotif estado,
            @QueryParam("clienteId") UUID clienteId,
            @QueryParam("canal") CanalNotif canal) {
        return Response.ok(service.listar(page, size, estado, clienteId, canal)).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "supervisor", "agente_cobranzas"})
    @Operation(summary = "Obtener una notificación por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(service.obtener(id)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas"})
    @Operation(summary = "Registrar una notificación")
    public Response registrar(@Valid NotificacionRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.registrar(req)).build();
    }

    @POST
    @Path("/{id}/enviar")
    @Consumes(MediaType.WILDCARD)
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas"})
    @Operation(summary = "Enviar la notificación (simulado)")
    public Response enviar(@PathParam("id") UUID id) {
        return Response.ok(service.enviar(id)).build();
    }

    @POST
    @Path("/{id}/reintentar")
    @Consumes(MediaType.WILDCARD)
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas"})
    @Operation(summary = "Reintentar el envío de una notificación")
    public Response reintentar(@PathParam("id") UUID id) {
        return Response.ok(service.reintentar(id)).build();
    }

    @POST
    @Path("/recordatorios-cuotas")
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas"})
    @Operation(summary = "Generar recordatorios de las cuotas pendientes/en mora de un arrendamiento")
    public Response recordatoriosCuotas(@Valid RecordatorioRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.recordatoriosCuotas(req)).build();
    }
}
