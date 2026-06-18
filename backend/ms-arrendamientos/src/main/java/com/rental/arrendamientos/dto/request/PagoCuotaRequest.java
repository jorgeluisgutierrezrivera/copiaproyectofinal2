package com.rental.arrendamientos.dto.request;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoCuotaRequest {
    /** Opcional: fecha del pago (por defecto hoy). */
    private LocalDate fechaPago;
}
