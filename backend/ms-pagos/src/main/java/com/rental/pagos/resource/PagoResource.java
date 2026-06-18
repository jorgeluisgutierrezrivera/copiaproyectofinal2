package com.rental.pagos.resource;

import com.rental.pagos.domain.enums.EstadoPago;
import com.rental.pagos.domain.enums.TipoOrigenPago;
import com.rental.pagos.dto.request.AnularRequest;
import com.rental.pagos.dto.request.PagoRequest;
import com.rental.pagos.service.PagoService;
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

@Path("/api/v1/pagos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Pagos", description = "Pagos y recibos transversales a alquileres y arrendamientos")
public class PagoResource {

    @Inject
    PagoService service;

    @GET
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas", "supervisor"})
    @Operation(summary = "Listar pagos (paginado, filtros)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("estado") EstadoPago estado,
            @QueryParam("clienteId") UUID clienteId,
            @QueryParam("tipoOrigen") TipoOrigenPago tipoOrigen,
            @QueryParam("referenciaId") UUID referenciaId) {
        return Response.ok(service.listar(page, size, estado, clienteId, tipoOrigen, referenciaId)).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas", "supervisor"})
    @Operation(summary = "Obtener un pago por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(service.obtenerDetalle(id)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas"})
    @Operation(summary = "Registrar un pago")
    public Response registrar(@Valid PagoRequest req) {
        return Response.status(Response.Status.CREATED).entity(service.registrar(req)).build();
    }

    @POST
    @Path("/{id}/anular")
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas"})
    @Operation(summary = "Anular un pago (reembolsado)")
    public Response anular(@PathParam("id") UUID id, AnularRequest req) {
        return Response.ok(service.anular(id, req != null ? req.getMotivo() : null)).build();
    }

    @POST
    @Path("/{id}/recibo")
    @Consumes(MediaType.WILDCARD)
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas"})
    @Operation(summary = "Emitir el recibo de un pago")
    public Response emitirRecibo(@PathParam("id") UUID id) {
        return Response.status(Response.Status.CREATED).entity(service.emitirRecibo(id)).build();
    }

    @GET
    @Path("/{id}/recibo")
    @RolesAllowed({"admin", "super_admin", "agente_cobranzas", "supervisor"})
    @Operation(summary = "Obtener el recibo de un pago")
    public Response obtenerRecibo(@PathParam("id") UUID id) {
        return Response.ok(service.obtenerRecibo(id)).build();
    }
}
