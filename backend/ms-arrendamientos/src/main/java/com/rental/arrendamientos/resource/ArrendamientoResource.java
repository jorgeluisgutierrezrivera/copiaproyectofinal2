package com.rental.arrendamientos.resource;

import com.rental.arrendamientos.domain.enums.EstadoArrend;
import com.rental.arrendamientos.dto.request.ArrendamientoRequest;
import com.rental.arrendamientos.dto.request.CancelarRequest;
import com.rental.arrendamientos.dto.request.CargoRequest;
import com.rental.arrendamientos.dto.request.FinalizarRequest;
import com.rental.arrendamientos.dto.request.InspeccionRequest;
import com.rental.arrendamientos.dto.request.PagoCuotaRequest;
import com.rental.arrendamientos.service.ArrendamientoService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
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

@Path("/api/v1/arrendamientos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Arrendamientos", description = "Arriendos de inmueble: cuotas, contratos, cargos e inspecciones")
public class ArrendamientoResource {

    @Inject
    ArrendamientoService service;

    @GET
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar arrendamientos (paginado, filtros)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("estado") EstadoArrend estado,
            @QueryParam("clienteId") UUID clienteId,
            @QueryParam("inmuebleId") UUID inmuebleId) {
        return Response.ok(service.listar(page, size, estado, clienteId, inmuebleId)).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Obtener un arrendamiento por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(service.obtenerDetalle(id)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Crear un arrendamiento (genera cuotas)")
    public Response crear(@Valid ArrendamientoRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.crear(req)).build();
    }

    @POST
    @Path("/{id}/finalizar")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Finalizar el arrendamiento")
    public Response finalizar(@PathParam("id") UUID id, FinalizarRequest req) {
        return Response.ok(service.finalizar(id, req != null ? req.getMotivo() : null)).build();
    }

    @POST
    @Path("/{id}/cancelar")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Cancelar el arrendamiento")
    public Response cancelar(@PathParam("id") UUID id, CancelarRequest req) {
        return Response.ok(service.cancelar(id, req != null ? req.getMotivo() : null)).build();
    }

    @GET
    @Path("/{id}/cuotas")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar cuotas del arrendamiento (recalcula mora)")
    public Response listarCuotas(@PathParam("id") UUID id) {
        return Response.ok(service.listarCuotas(id)).build();
    }

    @PATCH
    @Path("/cuotas/{id}/pagar")
    @Consumes(MediaType.WILDCARD)
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Marcar una cuota como pagada")
    public Response pagarCuota(@PathParam("id") UUID id, PagoCuotaRequest req) {
        return Response.ok(service.pagarCuota(id, req)).build();
    }

    @GET
    @Path("/{id}/cargos")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar cargos adicionales")
    public Response listarCargos(@PathParam("id") UUID id) {
        return Response.ok(service.listarCargos(id)).build();
    }

    @POST
    @Path("/{id}/cargos")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Agregar un cargo adicional")
    public Response agregarCargo(@PathParam("id") UUID id, @Valid CargoRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.agregarCargo(id, req)).build();
    }

    @POST
    @Path("/{id}/contrato")
    @Consumes(MediaType.WILDCARD)
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Generar el contrato del arrendamiento")
    public Response generarContrato(@PathParam("id") UUID id) {
        return Response.status(Response.Status.CREATED).entity(service.generarContrato(id)).build();
    }

    @GET
    @Path("/{id}/contrato")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Obtener el contrato del arrendamiento")
    public Response obtenerContrato(@PathParam("id") UUID id) {
        return Response.ok(service.obtenerContrato(id)).build();
    }

    @GET
    @Path("/{id}/inspecciones")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar inspecciones del arrendamiento")
    public Response listarInspecciones(@PathParam("id") UUID id) {
        return Response.ok(service.listarInspecciones(id)).build();
    }

    @POST
    @Path("/{id}/inspecciones")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Registrar una inspección")
    public Response registrarInspeccion(@PathParam("id") UUID id, @Valid InspeccionRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.registrarInspeccion(id, req)).build();
    }
}
