package com.rental.alquileres.resource;

import com.rental.alquileres.domain.enums.EstadoAlquilerV;
import com.rental.alquileres.dto.request.CancelarRequest;
import com.rental.alquileres.dto.request.CargoRequest;
import com.rental.alquileres.dto.request.DevolucionRequest;
import com.rental.alquileres.dto.request.EntregaRequest;
import com.rental.alquileres.dto.request.ReservaRequest;
import com.rental.alquileres.service.AlquilerService;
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

@Path("/api/v1/alquileres-vehiculo")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Alquileres de vehículo", description = "Reservas, contratos y cargos de alquiler")
public class AlquilerResource {

    @Inject
    AlquilerService service;

    @GET
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Listar alquileres (paginado, filtros)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("estado") EstadoAlquilerV estado,
            @QueryParam("clienteId") UUID clienteId,
            @QueryParam("vehiculoId") UUID vehiculoId) {
        return Response.ok(service.listar(page, size, estado, clienteId, vehiculoId)).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Obtener un alquiler por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(service.obtenerDetalle(id)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Crear una reserva de alquiler")
    public Response crear(@Valid ReservaRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.crear(req)).build();
    }

    @POST
    @Path("/{id}/entregar")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Entregar el vehículo (reservado -> activo)")
    public Response entregar(@PathParam("id") UUID id, @Valid EntregaRequest req) {
        return Response.ok(service.entregar(id, req)).build();
    }

    @POST
    @Path("/{id}/completar")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Completar el alquiler (devolución, cargos automáticos)")
    public Response completar(@PathParam("id") UUID id, @Valid DevolucionRequest req) {
        return Response.ok(service.completar(id, req)).build();
    }

    @POST
    @Path("/{id}/cancelar")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Cancelar el alquiler")
    public Response cancelar(@PathParam("id") UUID id, CancelarRequest req) {
        return Response.ok(service.cancelar(id, req != null ? req.getMotivo() : null)).build();
    }

    @GET
    @Path("/{id}/cargos")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Listar cargos adicionales del alquiler")
    public Response listarCargos(@PathParam("id") UUID id) {
        return Response.ok(service.listarCargos(id)).build();
    }

    @POST
    @Path("/{id}/cargos")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Agregar un cargo adicional")
    public Response agregarCargo(@PathParam("id") UUID id, @Valid CargoRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.agregarCargo(id, req)).build();
    }

    @POST
    @Path("/{id}/contrato")
    @Consumes(MediaType.WILDCARD) // POST sin cuerpo: no exigir Content-Type
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Generar el contrato del alquiler")
    public Response generarContrato(@PathParam("id") UUID id) {
        return Response.status(Response.Status.CREATED).entity(service.generarContrato(id)).build();
    }

    @GET
    @Path("/{id}/contrato")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Obtener el contrato del alquiler")
    public Response obtenerContrato(@PathParam("id") UUID id) {
        return Response.ok(service.obtenerContrato(id)).build();
    }
}
