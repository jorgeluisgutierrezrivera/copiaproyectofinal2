package com.rental.dashboard.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/** Solo nos interesa el total; ignoramos el resto del envelope de paginación. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PageRef {
    private long totalElements;
}
