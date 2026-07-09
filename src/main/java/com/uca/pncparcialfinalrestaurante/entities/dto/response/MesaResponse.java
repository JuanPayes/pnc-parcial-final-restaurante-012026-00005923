package com.uca.pncparcialfinalrestaurante.entities.dto.response;

import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoMesa;

public record MesaResponse(
        Long id,
        Integer numero,
        Integer capacidad,
        EstadoMesa estado,
        Long sucursalId,
        String sucursalNombre
) {
}
