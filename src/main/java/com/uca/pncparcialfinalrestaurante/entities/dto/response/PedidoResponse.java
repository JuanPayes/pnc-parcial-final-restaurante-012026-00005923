package com.uca.pncparcialfinalrestaurante.entities.dto.response;

import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long clienteId,
        String clienteNombre,
        Long mesaId,
        Integer mesaNumero,
        Long sucursalId,
        String sucursalNombre,
        EstadoPedido estado,
        List<PedidoItemResponse> items,
        BigDecimal total,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
}
