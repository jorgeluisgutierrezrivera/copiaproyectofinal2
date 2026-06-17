package com.rental.inmuebles.dto.response;

import com.rental.inmuebles.domain.enums.EstadoInmueble;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InmuebleDetalleResponse {
    private UUID id;
    private UUID tipoId;
    private String nombre;
    private String descripcion;
    private String direccion;
    private String ciudad;
    private String departamento;
    private String pais;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private BigDecimal areaM2;
    private int habitaciones;
    private int banos;
    private int mediosBanos;
    private int parqueos;
    private int pisos;
    private boolean amoblado;
    private BigDecimal precioMes;
    private BigDecimal depositoGarantia;
    private int mesesDeposito;
    private EstadoInmueble estado;
    private String imagenPrincipalUrl;
    private String notasInternas;
    private String propietarioNombre;
    private String propietarioContacto;
    private boolean activo;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
