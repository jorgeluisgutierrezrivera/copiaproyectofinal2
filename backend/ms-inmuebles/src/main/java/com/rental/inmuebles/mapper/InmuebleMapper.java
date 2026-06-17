package com.rental.inmuebles.mapper;

import com.rental.inmuebles.domain.entity.CaracteristicaInmueble;
import com.rental.inmuebles.domain.entity.ImagenInmueble;
import com.rental.inmuebles.domain.entity.Inmueble;
import com.rental.inmuebles.domain.entity.MantenimientoInmueble;
import com.rental.inmuebles.domain.entity.TipoInmueble;
import com.rental.inmuebles.dto.request.InmuebleRequest;
import com.rental.inmuebles.dto.request.TipoRequest;
import com.rental.inmuebles.dto.response.CaracteristicaResponse;
import com.rental.inmuebles.dto.response.ImagenResponse;
import com.rental.inmuebles.dto.response.InmuebleDetalleResponse;
import com.rental.inmuebles.dto.response.InmuebleResponse;
import com.rental.inmuebles.dto.response.MantenimientoResponse;
import com.rental.inmuebles.dto.response.TipoResponse;
import java.math.BigDecimal;

public final class InmuebleMapper {

    private InmuebleMapper() {
    }

    private static int orZero(Integer v) {
        return v != null ? v : 0;
    }

    public static TipoResponse toTipoResponse(TipoInmueble t) {
        return TipoResponse.builder()
                .id(t.getId()).nombre(t.getNombre()).descripcion(t.getDescripcion()).activo(t.isActivo())
                .build();
    }

    public static TipoInmueble toTipoEntity(TipoRequest r) {
        return TipoInmueble.builder()
                .nombre(r.getNombre()).descripcion(r.getDescripcion()).activo(true)
                .build();
    }

    public static InmuebleResponse toResponse(Inmueble i) {
        return InmuebleResponse.builder()
                .id(i.getId()).tipoId(i.getTipoId()).nombre(i.getNombre()).ciudad(i.getCiudad())
                .direccion(i.getDireccion()).habitaciones(i.getHabitaciones()).banos(i.getBanos())
                .precioMes(i.getPrecioMes()).estado(i.getEstado())
                .imagenPrincipalUrl(i.getImagenPrincipalUrl()).createdAt(i.getCreatedAt())
                .build();
    }

    public static InmuebleDetalleResponse toDetalle(Inmueble i) {
        return InmuebleDetalleResponse.builder()
                .id(i.getId()).tipoId(i.getTipoId()).nombre(i.getNombre()).descripcion(i.getDescripcion())
                .direccion(i.getDireccion()).ciudad(i.getCiudad()).departamento(i.getDepartamento())
                .pais(i.getPais()).latitud(i.getLatitud()).longitud(i.getLongitud()).areaM2(i.getAreaM2())
                .habitaciones(i.getHabitaciones()).banos(i.getBanos()).mediosBanos(i.getMediosBanos())
                .parqueos(i.getParqueos()).pisos(i.getPisos()).amoblado(i.isAmoblado())
                .precioMes(i.getPrecioMes()).depositoGarantia(i.getDepositoGarantia())
                .mesesDeposito(i.getMesesDeposito()).estado(i.getEstado())
                .imagenPrincipalUrl(i.getImagenPrincipalUrl()).notasInternas(i.getNotasInternas())
                .propietarioNombre(i.getPropietarioNombre()).propietarioContacto(i.getPropietarioContacto())
                .activo(i.isActivo()).createdAt(i.getCreatedAt()).updatedAt(i.getUpdatedAt())
                .build();
    }

    public static Inmueble toEntity(InmuebleRequest r) {
        return Inmueble.builder()
                .tipoId(r.getTipoId()).nombre(r.getNombre()).descripcion(r.getDescripcion())
                .direccion(r.getDireccion()).ciudad(r.getCiudad()).departamento(r.getDepartamento())
                .pais(r.getPais() != null && !r.getPais().isBlank() ? r.getPais() : "Bolivia")
                .latitud(r.getLatitud()).longitud(r.getLongitud()).areaM2(r.getAreaM2())
                .habitaciones(orZero(r.getHabitaciones())).banos(orZero(r.getBanos()))
                .mediosBanos(orZero(r.getMediosBanos())).parqueos(orZero(r.getParqueos()))
                .pisos(r.getPisos() != null ? r.getPisos() : 1)
                .amoblado(r.getAmoblado() != null && r.getAmoblado())
                .precioMes(r.getPrecioMes())
                .depositoGarantia(r.getDepositoGarantia() != null ? r.getDepositoGarantia() : BigDecimal.ZERO)
                .mesesDeposito(r.getMesesDeposito() != null ? r.getMesesDeposito() : 1)
                .imagenPrincipalUrl(r.getImagenPrincipalUrl()).notasInternas(r.getNotasInternas())
                .propietarioNombre(r.getPropietarioNombre()).propietarioContacto(r.getPropietarioContacto())
                .build();
    }

    public static ImagenResponse toImagenResponse(ImagenInmueble i) {
        return ImagenResponse.builder()
                .id(i.getId()).inmuebleId(i.getInmuebleId()).url(i.getUrl())
                .descripcion(i.getDescripcion()).orden(i.getOrden())
                .build();
    }

    public static CaracteristicaResponse toCaracteristicaResponse(CaracteristicaInmueble c) {
        return CaracteristicaResponse.builder()
                .id(c.getId()).inmuebleId(c.getInmuebleId()).caracteristica(c.getCaracteristica())
                .build();
    }

    public static MantenimientoResponse toMantenimientoResponse(MantenimientoInmueble m) {
        return MantenimientoResponse.builder()
                .id(m.getId()).inmuebleId(m.getInmuebleId()).descripcion(m.getDescripcion())
                .tipo(m.getTipo()).fechaSolicitud(m.getFechaSolicitud()).fechaEjecucion(m.getFechaEjecucion())
                .proveedor(m.getProveedor()).costo(m.getCosto()).registradoPor(m.getRegistradoPor())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
