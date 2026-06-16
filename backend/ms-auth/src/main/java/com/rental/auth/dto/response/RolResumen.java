package com.rental.auth.dto.response;

import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RolResumen {
    private UUID id;
    private String nombre;
}
