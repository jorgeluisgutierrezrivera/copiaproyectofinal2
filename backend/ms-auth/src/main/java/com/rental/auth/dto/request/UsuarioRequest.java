package com.rental.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioRequest {

    @NotBlank(message = "El keycloak_sub es requerido")
    @Size(max = 255)
    private String keycloakSub;

    @NotBlank(message = "El nombre es requerido")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "El apellido es requerido")
    @Size(max = 100)
    private String apellido;

    @NotBlank(message = "El email es requerido")
    @Email(message = "Email inválido")
    @Size(max = 254)
    private String email;

    @Size(max = 20)
    private String telefono;

    @NotNull(message = "El rol es requerido")
    private UUID rolId;
}
