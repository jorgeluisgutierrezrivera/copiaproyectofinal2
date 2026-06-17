package com.rental.vehiculos.mapper;

import com.rental.vehiculos.domain.entity.CategoriaVehiculo;
import com.rental.vehiculos.domain.entity.ImagenVehiculo;
import com.rental.vehiculos.domain.entity.MantenimientoVehiculo;
import com.rental.vehiculos.domain.entity.Vehiculo;
import com.rental.vehiculos.dto.request.CategoriaRequest;
import com.rental.vehiculos.dto.request.VehiculoRequest;
import com.rental.vehiculos.dto.response.CategoriaResponse;
import com.rental.vehiculos.dto.response.ImagenResponse;
import com.rental.vehiculos.dto.response.MantenimientoResponse;
import com.rental.vehiculos.dto.response.VehiculoDetalleResponse;
import com.rental.vehiculos.dto.response.VehiculoResponse;

public final class VehiculoMapper {

    private VehiculoMapper() {
    }

    public static CategoriaResponse toCategoriaResponse(CategoriaVehiculo c) {
        return CategoriaResponse.builder()
                .id(c.getId()).nombre(c.getNombre()).descripcion(c.getDescripcion())
                .precioDia(c.getPrecioDia()).precioSemana(c.getPrecioSemana()).precioMes(c.getPrecioMes())
                .deposito(c.getDeposito()).kmLibreDia(c.getKmLibreDia()).costoKmExtra(c.getCostoKmExtra())
                .pasajerosMax(c.getPasajerosMax()).activo(c.isActivo())
                .build();
    }

    public static CategoriaVehiculo toCategoriaEntity(CategoriaRequest r) {
        return CategoriaVehiculo.builder()
                .nombre(r.getNombre()).descripcion(r.getDescripcion())
                .precioDia(r.getPrecioDia()).precioSemana(r.getPrecioSemana()).precioMes(r.getPrecioMes())
                .deposito(r.getDeposito())
                .kmLibreDia(r.getKmLibreDia() != null ? r.getKmLibreDia() : 200)
                .costoKmExtra(r.getCostoKmExtra())
                .pasajerosMax(r.getPasajerosMax() != null ? r.getPasajerosMax() : 5)
                .activo(true)
                .build();
    }

    public static VehiculoResponse toResponse(Vehiculo v) {
        return VehiculoResponse.builder()
                .id(v.getId()).categoriaId(v.getCategoriaId()).marca(v.getMarca()).modelo(v.getModelo())
                .anio(v.getAnio()).placa(v.getPlaca()).color(v.getColor()).estado(v.getEstado())
                .kilometrajeActual(v.getKilometrajeActual()).imagenPrincipalUrl(v.getImagenPrincipalUrl())
                .createdAt(v.getCreatedAt())
                .build();
    }

    public static VehiculoDetalleResponse toDetalle(Vehiculo v) {
        return VehiculoDetalleResponse.builder()
                .id(v.getId()).categoriaId(v.getCategoriaId()).marca(v.getMarca()).modelo(v.getModelo())
                .anio(v.getAnio()).placa(v.getPlaca()).color(v.getColor()).nroChasis(v.getNroChasis())
                .nroMotor(v.getNroMotor()).tipoCombustible(v.getTipoCombustible())
                .capacidadTanque(v.getCapacidadTanque()).kilometrajeActual(v.getKilometrajeActual())
                .estado(v.getEstado()).imagenPrincipalUrl(v.getImagenPrincipalUrl())
                .ubicacionActual(v.getUbicacionActual()).notas(v.getNotas()).activo(v.isActivo())
                .createdAt(v.getCreatedAt()).updatedAt(v.getUpdatedAt())
                .build();
    }

    public static Vehiculo toEntity(VehiculoRequest r) {
        return Vehiculo.builder()
                .categoriaId(r.getCategoriaId()).marca(r.getMarca()).modelo(r.getModelo())
                .anio(r.getAnio()).placa(r.getPlaca()).color(r.getColor()).nroChasis(r.getNroChasis())
                .nroMotor(r.getNroMotor()).tipoCombustible(r.getTipoCombustible())
                .capacidadTanque(r.getCapacidadTanque()).imagenPrincipalUrl(r.getImagenPrincipalUrl())
                .ubicacionActual(r.getUbicacionActual()).notas(r.getNotas())
                .kilometrajeActual(0)
                .build();
    }

    public static ImagenResponse toImagenResponse(ImagenVehiculo i) {
        return ImagenResponse.builder()
                .id(i.getId()).vehiculoId(i.getVehiculoId()).url(i.getUrl())
                .descripcion(i.getDescripcion()).orden(i.getOrden())
                .build();
    }

    public static MantenimientoResponse toMantenimientoResponse(MantenimientoVehiculo m) {
        return MantenimientoResponse.builder()
                .id(m.getId()).vehiculoId(m.getVehiculoId()).tipo(m.getTipo())
                .descripcion(m.getDescripcion()).taller(m.getTaller()).fechaEntrada(m.getFechaEntrada())
                .fechaSalida(m.getFechaSalida()).kmEntrada(m.getKmEntrada()).costo(m.getCosto())
                .registradoPor(m.getRegistradoPor()).createdAt(m.getCreatedAt())
                .build();
    }
}
