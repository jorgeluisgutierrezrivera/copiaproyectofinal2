package com.rental.arrendamientos.dto.response;

import com.rental.arrendamientos.domain.enums.TipoInspeccion;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InspeccionResponse {
    private UUID id;
    private UUID arrendamientoId;
    private TipoInspeccion tipo;
    private LocalDate fecha;
    private String descripcion;
    private String condicionGeneral;
    private String fotosUrl;
    private String observaciones;
    private UUID realizadoPor;
    private OffsetDateTime createdAt;
}
