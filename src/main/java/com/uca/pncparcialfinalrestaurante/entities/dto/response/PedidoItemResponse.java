package com.uca.pncparcialfinalrestaurante.entities.dto.response;

import java.math.BigDecimal;

public record PedidoItemResponse(
        Long id,
        Long productoId,
        String productoNombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
}
