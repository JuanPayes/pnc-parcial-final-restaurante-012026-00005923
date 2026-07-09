package com.uca.pncparcialfinalrestaurante.helpers.mappers;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.SucursalRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.SucursalResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Sucursal;
import org.springframework.stereotype.Component;

@Component
public class SucursalMapper {

    public Sucursal toEntity(SucursalRequest request) {
        return Sucursal.builder()
                .nombre(request.nombre())
                .direccion(request.direccion())
                .telefono(request.telefono())
                .build();
    }

    public SucursalResponse toResponse(Sucursal sucursal) {
        return new SucursalResponse(
                sucursal.getId(),
                sucursal.getNombre(),
                sucursal.getDireccion(),
                sucursal.getTelefono(),
                sucursal.isActiva(),
                sucursal.getFechaCreacion()
        );
    }
}
