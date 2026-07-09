package com.uca.pncparcialfinalrestaurante.helpers.mappers;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.MesaRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.MesaResponse;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoMesa;
import com.uca.pncparcialfinalrestaurante.entities.model.Mesa;
import com.uca.pncparcialfinalrestaurante.entities.model.Sucursal;
import org.springframework.stereotype.Component;

@Component
public class MesaMapper {

    public Mesa toEntity(MesaRequest request, Sucursal sucursal) {
        return Mesa.builder()
                .numero(request.numero())
                .capacidad(request.capacidad())
                .estado(request.estado() != null ? request.estado() : EstadoMesa.DISPONIBLE)
                .sucursal(sucursal)
                .build();
    }

    public MesaResponse toResponse(Mesa mesa) {
        return new MesaResponse(
                mesa.getId(),
                mesa.getNumero(),
                mesa.getCapacidad(),
                mesa.getEstado(),
                mesa.getSucursal().getId(),
                mesa.getSucursal().getNombre()
        );
    }
}
