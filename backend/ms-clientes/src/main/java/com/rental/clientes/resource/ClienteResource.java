package com.rental.clientes.resource;

import com.rental.clientes.domain.enums.EstadoCliente;
import com.rental.clientes.dto.request.ClienteRequest;
import com.rental.clientes.dto.request.DocumentoRequest;
import com.rental.clientes.dto.request.ListaNegraRequest;
import com.rental.clientes.service.ClienteService;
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

@Path("/api/v1/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Clientes", description = "Gestión de clientes, documentos e historial")
public class ClienteResource {

    private static final String[] GESTORES = {"admin", "super_admin", "agente_vehiculos", "agente_inmuebles"};

    @Inject
    ClienteService service;

    @GET
    @Operation(summary = "Listar clientes (paginado, con búsqueda y filtro por estado)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @QueryParam("estado") EstadoCliente estado,
            @QueryParam("q") String q) {
        return Response.ok(service.listar(page, size, estado, q)).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Obtener un cliente por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(service.obtenerDetalle(id)).build();
    }

    @POST
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "agente_inmuebles"})
    @Operation(summary = "Registrar un cliente")
    public Response crear(@Valid ClienteRequest request) {
        return Response.status(Response.Status.CREATED).entity(service.crear(request)).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "agente_inmuebles"})
    @Operation(summary = "Actualizar un cliente")
    public Response actualizar(@PathParam("id") UUID id, @Valid ClienteRequest request) {
        return Response.ok(service.actualizar(id, request)).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Dar de baja (lógica) un cliente")
    public Response darDeBaja(@PathParam("id") UUID id) {
        service.darDeBaja(id);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}/lista-negra")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Poner o quitar a un cliente de la lista negra")
    public Response cambiarListaNegra(@PathParam("id") UUID id, ListaNegraRequest request) {
        return Response.ok(service.cambiarListaNegra(id, request)).build();
    }

    @GET
    @Path("/{id}/documentos")
    @Operation(summary = "Listar documentos de un cliente")
    public Response listarDocumentos(@PathParam("id") UUID id) {
        return Response.ok(service.listarDocumentos(id)).build();
    }

    @POST
    @Path("/{id}/documentos")
    @RolesAllowed({"admin", "super_admin", "agente_vehiculos", "agente_inmuebles"})
    @Operation(summary = "Agregar un documento a un cliente")
    public Response agregarDocumento(@PathParam("id") UUID id, @Valid DocumentoRequest request) {
        return Response.status(Response.Status.CREATED).entity(service.agregarDocumento(id, request)).build();
    }

    @GET
    @Path("/{id}/historial")
    @Operation(summary = "Listar el historial de estados de un cliente")
    public Response listarHistorial(@PathParam("id") UUID id) {
        return Response.ok(service.listarHistorial(id)).build();
    }
}
