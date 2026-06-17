package com.rental.inmuebles.resource;

import com.rental.inmuebles.domain.enums.EstadoInmueble;
import com.rental.inmuebles.dto.request.CaracteristicaRequest;
import com.rental.inmuebles.dto.request.CierreMantenimientoRequest;
import com.rental.inmuebles.dto.request.EstadoRequest;
import com.rental.inmuebles.dto.request.ImagenRequest;
import com.rental.inmuebles.dto.request.InmuebleRequest;
import com.rental.inmuebles.dto.request.MantenimientoRequest;
import com.rental.inmuebles.dto.request.TipoRequest;
import com.rental.inmuebles.service.InmuebleService;
import com.rental.inmuebles.service.TipoInmuebleService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/v1/inmuebles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Inmuebles", description = "Catálogo de inmuebles, tipos, imágenes, características y mantenimientos")
public class InmuebleResource {

    @Inject
    InmuebleService inmuebleService;

    @Inject
    TipoInmuebleService tipoService;

    // ── Tipos ────────────────────────────────────────────────
    @GET
    @Path("/tipos")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar tipos de inmueble")
    public Response listarTipos() {
        return Response.ok(tipoService.listar()).build();
    }

    @POST
    @Path("/tipos")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Crear tipo de inmueble")
    public Response crearTipo(@Valid TipoRequest req) {
        return Response.status(Response.Status.CREATED).entity(tipoService.crear(req)).build();
    }

    @PUT
    @Path("/tipos/{id}")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Actualizar tipo de inmueble")
    public Response actualizarTipo(@PathParam("id") UUID id, @Valid TipoRequest req) {
        return Response.ok(tipoService.actualizar(id, req)).build();
    }

    // ── Inmuebles ────────────────────────────────────────────
    @GET
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar inmuebles (paginado, filtros)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("estado") EstadoInmueble estado,
            @QueryParam("tipoId") UUID tipoId,
            @QueryParam("ciudad") String ciudad,
            @QueryParam("q") String q) {
        return Response.ok(inmuebleService.listar(page, size, estado, tipoId, ciudad, q)).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Obtener un inmueble por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(inmuebleService.obtenerDetalle(id)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Registrar un inmueble")
    public Response crear(@Valid InmuebleRequest req) {
        return Response.status(Response.Status.CREATED).entity(inmuebleService.crear(req)).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Actualizar un inmueble")
    public Response actualizar(@PathParam("id") UUID id, @Valid InmuebleRequest req) {
        return Response.ok(inmuebleService.actualizar(id, req)).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Dar de baja un inmueble")
    public Response darDeBaja(@PathParam("id") UUID id) {
        inmuebleService.darDeBaja(id);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}/estado")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Cambiar el estado operativo del inmueble")
    public Response cambiarEstado(@PathParam("id") UUID id, @Valid EstadoRequest req) {
        return Response.ok(inmuebleService.cambiarEstado(id, req.getEstado())).build();
    }

    // ── Imágenes ─────────────────────────────────────────────
    @GET
    @Path("/{id}/imagenes")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar imágenes del inmueble")
    public Response listarImagenes(@PathParam("id") UUID id) {
        return Response.ok(inmuebleService.listarImagenes(id)).build();
    }

    @POST
    @Path("/{id}/imagenes")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Agregar imagen al inmueble")
    public Response agregarImagen(@PathParam("id") UUID id, @Valid ImagenRequest req) {
        return Response.status(Response.Status.CREATED).entity(inmuebleService.agregarImagen(id, req)).build();
    }

    // ── Características ────────────────────────────────────────
    @GET
    @Path("/{id}/caracteristicas")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar características del inmueble")
    public Response listarCaracteristicas(@PathParam("id") UUID id) {
        return Response.ok(inmuebleService.listarCaracteristicas(id)).build();
    }

    @POST
    @Path("/{id}/caracteristicas")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Agregar una característica")
    public Response agregarCaracteristica(@PathParam("id") UUID id, @Valid CaracteristicaRequest req) {
        return Response.status(Response.Status.CREATED).entity(inmuebleService.agregarCaracteristica(id, req)).build();
    }

    @DELETE
    @Path("/caracteristicas/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Eliminar una característica")
    public Response eliminarCaracteristica(@PathParam("id") UUID id) {
        inmuebleService.eliminarCaracteristica(id);
        return Response.noContent().build();
    }

    // ── Mantenimientos ───────────────────────────────────────
    @GET
    @Path("/{id}/mantenimientos")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles", "supervisor"})
    @Operation(summary = "Listar mantenimientos del inmueble")
    public Response listarMantenimientos(@PathParam("id") UUID id) {
        return Response.ok(inmuebleService.listarMantenimientos(id)).build();
    }

    @POST
    @Path("/{id}/mantenimientos")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Registrar (abrir) un mantenimiento")
    public Response abrirMantenimiento(@PathParam("id") UUID id, @Valid MantenimientoRequest req) {
        return Response.status(Response.Status.CREATED).entity(inmuebleService.abrirMantenimiento(id, req)).build();
    }

    @PATCH
    @Path("/mantenimientos/{id}/cerrar")
    @RolesAllowed({"admin", "super_admin", "agente_inmuebles"})
    @Operation(summary = "Cerrar un mantenimiento")
    public Response cerrarMantenimiento(@PathParam("id") UUID id, @Valid CierreMantenimientoRequest req) {
        return Response.ok(inmuebleService.cerrarMantenimiento(id, req)).build();
    }
}
