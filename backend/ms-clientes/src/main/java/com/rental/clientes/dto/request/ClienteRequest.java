package com.rental.clientes.dto.request;

import com.rental.clientes.domain.enums.TipoDocumento;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteRequest {

    @NotBlank(message = "El nombre es requerido")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "El apellido es requerido")
    @Size(max = 100)
    private String apellido;

    @Email(message = "Email inválido")
    @Size(max = 254)
    private String email;

    @Size(max = 20)
    private String telefono;

    @Size(max = 20)
    private String celular;

    @NotBlank(message = "El número de documento es requerido")
    @Size(max = 30)
    private String nroDocumento;

    @NotNull(message = "El tipo de documento es requerido")
    private TipoDocumento tipoDocumento;

    private LocalDate fechaNacimiento;
    private String direccion;

    @Size(max = 100)
    private String ciudad;

    @Size(max = 100)
    private String departamento;

    @Size(max = 100)
    private String pais;

    private String referencia;
    private String notasInternas;
}
