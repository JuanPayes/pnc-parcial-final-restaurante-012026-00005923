package com.uca.pncparcialfinalrestaurante.security;

import com.uca.pncparcialfinalrestaurante.entities.model.Usuario;
import com.uca.pncparcialfinalrestaurante.repository.PedidoItemRepository;
import com.uca.pncparcialfinalrestaurante.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Igual que MesaSecurity, pero para pedidos: cubre tanto la regla del Encargado de turno
// (pedido de su sucursal) como la del Cliente (solo sus propios pedidos).
@Component("pedidoSecurity")
@RequiredArgsConstructor
public class PedidoSecurity {

    private final PedidoRepository pedidoRepository;
    private final PedidoItemRepository pedidoItemRepository;

    public boolean esDeSuSucursal(Long pedidoId, UsuarioPrincipal principal) {
        Usuario usuario = principal.getUsuario();
        if (usuario.getSucursal() == null) {
            return false;
        }
        return pedidoRepository.findById(pedidoId)
                .map(pedido -> pedido.getSucursal().getId().equals(usuario.getSucursal().getId()))
                .orElse(false);
    }

    public boolean esDelCliente(Long pedidoId, UsuarioPrincipal principal) {
        return pedidoRepository.findById(pedidoId)
                .map(pedido -> pedido.getCliente().getId().equals(principal.getUsuario().getId()))
                .orElse(false);
    }

    // Para endpoints que reciben el id del PedidoItem en vez del id del Pedido
    // (actualizar cantidad / eliminar un item puntual).
    public boolean itemEsDeSuSucursal(Long itemId, UsuarioPrincipal principal) {
        Usuario usuario = principal.getUsuario();
        if (usuario.getSucursal() == null) {
            return false;
        }
        return pedidoItemRepository.findById(itemId)
                .map(item -> item.getPedido().getSucursal().getId().equals(usuario.getSucursal().getId()))
                .orElse(false);
    }
}
