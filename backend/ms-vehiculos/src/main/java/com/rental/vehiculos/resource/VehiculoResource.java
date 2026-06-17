package com.rental.vehiculos.resource;

import com.rental.vehiculos.domain.enums.EstadoVehiculo;
import com.rental.vehiculos.dto.request.CategoriaRequest;
import com.rental.vehiculos.dto.request.CierreMantenimientoRequest;
import com.rental.vehiculos.dto.request.EstadoRequest;
import com.rental.vehiculos.dto.request.ImagenRequest;
import com.rental.vehiculos.dto.request.KilometrajeRequest;
import com.rental.vehiculos.dto.request.MantenimientoRequest;
import com.rental.vehiculos.dto.request.VehiculoRequest;
import com.rental.vehiculos.service.CategoriaService;
import com.rental.vehiculos.service.VehiculoService;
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

@Path("/api/v1/vehiculos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Vehículos", description = "Flota, categorías, imágenes y mantenimientos")
public class VehiculoResource {

    @Inject
    VehiculoService vehiculoService;

    @Inject
    CategoriaService categoriaService;

    // ── Categorías ───────────────────────────────────────────
    @GET
    @Path("/categorias")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Listar categorías de vehículo")
    public Response listarCategorias() {
        return Response.ok(categoriaService.listar()).build();
    }

    @POST
    @Path("/categorias")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Crear categoría")
    public Response crearCategoria(@Valid CategoriaRequest req) {
        return Response.status(Response.Status.CREATED).entity(categoriaService.crear(req)).build();
    }

    @PUT
    @Path("/categorias/{id}")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Actualizar categoría")
    public Response actualizarCategoria(@PathParam("id") UUID id, @Valid CategoriaRequest req) {
        return Response.ok(categoriaService.actualizar(id, req)).build();
    }

    // ── Vehículos ────────────────────────────────────────────
    @GET
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Listar vehículos (paginado, filtros)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("estado") EstadoVehiculo estado,
            @QueryParam("categoriaId") UUID categoriaId,
            @QueryParam("q") String q) {
        return Response.ok(vehiculoService.listar(page, size, estado, categoriaId, q)).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Obtener un vehículo por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(vehiculoService.obtenerDetalle(id)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Registrar un vehículo")
    public Response crear(@Valid VehiculoRequest req) {
        return Response.status(Response.Status.CREATED).entity(vehiculoService.crear(req)).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Actualizar un vehículo")
    public Response actualizar(@PathParam("id") UUID id, @Valid VehiculoRequest req) {
        return Response.ok(vehiculoService.actualizar(id, req)).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Dar de baja un vehículo")
    public Response darDeBaja(@PathParam("id") UUID id) {
        vehiculoService.darDeBaja(id);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}/estado")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Cambiar el estado operativo del vehículo")
    public Response cambiarEstado(@PathParam("id") UUID id, @Valid EstadoRequest req) {
        return Response.ok(vehiculoService.cambiarEstado(id, req.getEstado())).build();
    }

    @PATCH
    @Path("/{id}/kilometraje")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Actualizar el kilometraje del vehículo (lo usa ms-alquileres-v al completar)")
    public Response cambiarKilometraje(@PathParam("id") UUID id, @Valid KilometrajeRequest req) {
        return Response.ok(vehiculoService.cambiarKilometraje(id, req.getKilometraje())).build();
    }

    // ── Imágenes ─────────────────────────────────────────────
    @GET
    @Path("/{id}/imagenes")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Listar imágenes del vehículo")
    public Response listarImagenes(@PathParam("id") UUID id) {
        return Response.ok(vehiculoService.listarImagenes(id)).build();
    }

    @POST
    @Path("/{id}/imagenes")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Agregar imagen al vehículo")
    public Response agregarImagen(@PathParam("id") UUID id, @Valid ImagenRequest req) {
        return Response.status(Response.Status.CREATED).entity(vehiculoService.agregarImagen(id, req)).build();
    }

    // ── Mantenimientos ───────────────────────────────────────
    @GET
    @Path("/{id}/mantenimientos")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "supervisor"})
    @Operation(summary = "Listar mantenimientos del vehículo")
    public Response listarMantenimientos(@PathParam("id") UUID id) {
        return Response.ok(vehiculoService.listarMantenimientos(id)).build();
    }

    @POST
    @Path("/{id}/mantenimientos")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Registrar (abrir) un mantenimiento")
    public Response abrirMantenimiento(@PathParam("id") UUID id, @Valid MantenimientoRequest req) {
        return Response.status(Response.Status.CREATED).entity(vehiculoService.abrirMantenimiento(id, req)).build();
    }

    @PATCH
    @Path("/mantenimientos/{id}/cerrar")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos"})
    @Operation(summary = "Cerrar un mantenimiento")
    public Response cerrarMantenimiento(@PathParam("id") UUID id, @Valid CierreMantenimientoRequest req) {
        return Response.ok(vehiculoService.cerrarMantenimiento(id, req)).build();
    }
}
