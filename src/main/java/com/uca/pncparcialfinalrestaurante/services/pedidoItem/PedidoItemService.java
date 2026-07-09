package com.uca.pncparcialfinalrestaurante.services.pedidoItem;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.PedidoItemRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.PedidoItemResponse;

import java.util.List;

// Gestiona items individuales de un pedido que todavia esta PENDIENTE
// (agregar/quitar productos antes de que el pedido se confirme). El alta inicial de items
// ocurre dentro de PedidoService.crear(); este servicio cubre las modificaciones posteriores.
public interface PedidoItemService {

    List<PedidoItemResponse> listarPorPedido(Long pedidoId);

    PedidoItemResponse agregar(Long pedidoId, PedidoItemRequest request);

    PedidoItemResponse actualizarCantidad(Long itemId, Integer cantidad);

    void eliminar(Long itemId);
}
