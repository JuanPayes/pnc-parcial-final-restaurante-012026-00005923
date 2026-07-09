package com.uca.pncparcialfinalrestaurante.entities.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// El cliente no viaja en el body: se toma del usuario autenticado (JWT) en la capa de servicio,
// para que un cliente no pueda crear pedidos a nombre de otro.
public record PedidoRequest(

        @NotNull(message = "La mesa es obligatoria")
        Long mesaId,

        @NotEmpty(message = "El pedido debe tener al menos un producto")
        @Valid
        List<PedidoItemRequest> items
) {
}
