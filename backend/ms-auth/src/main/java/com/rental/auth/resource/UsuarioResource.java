package com.rental.auth.resource;

import com.rental.auth.dto.request.UsuarioRequest;
import com.rental.auth.dto.request.UsuarioUpdateRequest;
import com.rental.auth.service.IdentidadJwt;
import com.rental.auth.service.UsuarioService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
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
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/v1/auth/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Usuarios", description = "Identidad local, perfil y administración de usuarios")
public class UsuarioResource {

    @Inject
    UsuarioService service;

    @Inject
    SecurityIdentity identity;

    @GET
    @Path("/me")
    @Operation(summary = "Resuelve (o aprovisiona) el usuario actual a partir del JWT")
    public Response me(@Context HttpHeaders headers) {
        IdentidadJwt id = construirIdentidad();
        String ip = headers.getHeaderString("X-Forwarded-For");
        String userAgent = headers.getHeaderString(HttpHeaders.USER_AGENT);
        return Response.ok(service.resolveOrProvision(id, ip, userAgent)).build();
    }

    /** Extrae los claims del JWT desde el SecurityIdentity (su principal es un JsonWebToken). */
    private IdentidadJwt construirIdentidad() {
        String sub = identity.getPrincipal() != null ? identity.getPrincipal().getName() : null;
        String email = null;
        String given = null;
        String family = null;
        if (identity.getPrincipal() instanceof JsonWebToken token) {
            if (token.getSubject() != null) {
                sub = token.getSubject();
            }
            email = token.getClaim("email");
            given = token.getClaim("given_name");
            family = token.getClaim("family_name");
        }
        return new IdentidadJwt(sub, email, given, family, identity.getRoles());
    }

    @GET
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Listar usuarios (paginado)")
    public Response listar(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        return Response.ok(service.listar(page, size)).build();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Obtener un usuario por id")
    public Response obtener(@PathParam("id") UUID id) {
        return Response.ok(service.obtener(id)).build();
    }

    @POST
    @RolesAllowed("super_admin")
    @Operation(summary = "Crear (pre-registrar) un usuario")
    public Response crear(@Valid UsuarioRequest request) {
        return Response.status(Response.Status.CREATED).entity(service.crear(request)).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"admin", "super_admin"})
    @Operation(summary = "Actualizar rol, estado o datos de un usuario")
    public Response actualizar(@PathParam("id") UUID id, @Valid UsuarioUpdateRequest request) {
        boolean superAdmin = identity.hasRole("super_admin");
        return Response.ok(service.actualizar(id, request, superAdmin)).build();
    }
}
