package com.uca.pncparcialfinalrestaurante.services.pedidoItem;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.PedidoItemRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.PedidoItemResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Pedido;
import com.uca.pncparcialfinalrestaurante.entities.model.PedidoItem;
import com.uca.pncparcialfinalrestaurante.entities.model.Producto;
import com.uca.pncparcialfinalrestaurante.exceptions.BusinessRuleException;
import com.uca.pncparcialfinalrestaurante.exceptions.ResourceNotFoundException;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoPedido;
import com.uca.pncparcialfinalrestaurante.helpers.mappers.PedidoMapper;
import com.uca.pncparcialfinalrestaurante.repository.PedidoItemRepository;
import com.uca.pncparcialfinalrestaurante.repository.PedidoRepository;
import com.uca.pncparcialfinalrestaurante.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PedidoItemServiceImpl implements PedidoItemService {

    private final PedidoItemRepository pedidoItemRepository;
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final PedidoMapper pedidoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PedidoItemResponse> listarPorPedido(Long pedidoId) {
        return pedidoMapper.toItemResponses(pedidoItemRepository.findByPedidoId(pedidoId));
    }

    @Override
    public PedidoItemResponse agregar(Long pedidoId, PedidoItemRequest request) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> ResourceNotFoundException.of("Pedido", pedidoId));
        validarPendiente(pedido);

        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> ResourceNotFoundException.of("Producto", request.productoId()));

        if (!producto.isDisponible()) {
            throw new BusinessRuleException("El producto '" + producto.getNombre() + "' no esta disponible");
        }

        PedidoItem item = PedidoItem.builder()
                .producto(producto)
                .cantidad(request.cantidad())
                .precioUnitario(producto.getPrecio())
                .build();

        pedido.addItem(item);
        pedido.recalcularTotal();
        pedidoRepository.save(pedido);

        return pedidoMapper.toItemResponse(item);
    }

    @Override
    public PedidoItemResponse actualizarCantidad(Long itemId, Integer cantidad) {
        PedidoItem item = buscarPorId(itemId);
        Pedido pedido = item.getPedido();
        validarPendiente(pedido);

        item.setCantidad(cantidad);
        pedido.recalcularTotal();
        pedidoRepository.save(pedido);

        return pedidoMapper.toItemResponse(item);
    }

    @Override
    public void eliminar(Long itemId) {
        PedidoItem item = buscarPorId(itemId);
        Pedido pedido = item.getPedido();
        validarPendiente(pedido);

        if (pedido.getItems().size() == 1) {
            throw new BusinessRuleException("Un pedido no puede quedar sin productos; cancele el pedido en su lugar");
        }

        pedido.getItems().remove(item);
        item.setPedido(null);
        pedido.recalcularTotal();
        pedidoRepository.save(pedido);
    }

    private void validarPendiente(Pedido pedido) {
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new BusinessRuleException("Solo se pueden modificar productos de un pedido en estado PENDIENTE");
        }
    }

    private PedidoItem buscarPorId(Long id) {
        return pedidoItemRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("PedidoItem", id));
    }
}
