package com.rental.clientes.dto.request;

import com.rental.clientes.domain.enums.TipoDocumento;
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
public class DocumentoRequest {

    @NotNull(message = "El tipo de documento es requerido")
    private TipoDocumento tipoDoc;

    @Size(max = 120)
    private String descripcion;

    @NotBlank(message = "La URL del archivo es requerida")
    private String archivoUrl;

    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
}
