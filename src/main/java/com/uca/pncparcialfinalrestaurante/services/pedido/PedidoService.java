package com.uca.pncparcialfinalrestaurante.services.pedido;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.PedidoRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.PedidoResponse;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoPedido;

import java.util.List;

public interface PedidoService {

    // clienteId no viaja en el PedidoRequest: lo resuelve quien llama (a futuro, desde el JWT autenticado).
    PedidoResponse crear(Long clienteId, PedidoRequest request);

    PedidoResponse obtenerPorId(Long id);

    List<PedidoResponse> listarPorCliente(Long clienteId);

    // Pensado para el Encargado de turno: solo pedidos de su propia sucursal.
    List<PedidoResponse> listarPorSucursal(Long sucursalId);

    PedidoResponse actualizarEstado(Long id, EstadoPedido nuevoEstado);

    PedidoResponse cancelar(Long id);
}
