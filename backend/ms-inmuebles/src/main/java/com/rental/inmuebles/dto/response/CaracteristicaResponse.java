package com.rental.inmuebles.dto.response;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CaracteristicaResponse {
    private UUID id;
    private UUID inmuebleId;
    private String caracteristica;
}
