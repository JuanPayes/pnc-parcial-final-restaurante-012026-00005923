package com.uca.pncparcialfinalrestaurante.services.pedido;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.PedidoItemRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.PedidoRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.PedidoResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Mesa;
import com.uca.pncparcialfinalrestaurante.entities.model.Pedido;
import com.uca.pncparcialfinalrestaurante.entities.model.PedidoItem;
import com.uca.pncparcialfinalrestaurante.entities.model.Producto;
import com.uca.pncparcialfinalrestaurante.entities.model.Usuario;
import com.uca.pncparcialfinalrestaurante.exceptions.BusinessRuleException;
import com.uca.pncparcialfinalrestaurante.exceptions.ResourceNotFoundException;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoMesa;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoPedido;
import com.uca.pncparcialfinalrestaurante.helpers.mappers.PedidoMapper;
import com.uca.pncparcialfinalrestaurante.repository.MesaRepository;
import com.uca.pncparcialfinalrestaurante.repository.PedidoRepository;
import com.uca.pncparcialfinalrestaurante.repository.ProductoRepository;
import com.uca.pncparcialfinalrestaurante.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class PedidoServiceImpl implements PedidoService {

    private static final Set<EstadoPedido> ESTADOS_FINALES = Set.of(EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO);

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MesaRepository mesaRepository;
    private final ProductoRepository productoRepository;
    private final PedidoMapper pedidoMapper;

    @Override
    public PedidoResponse crear(Long clienteId, PedidoRequest request) {
        Usuario cliente = usuarioRepository.findById(clienteId)
                .orElseThrow(() -> ResourceNotFoundException.of("Usuario", clienteId));

        Mesa mesa = mesaRepository.findById(request.mesaId())
                .orElseThrow(() -> ResourceNotFoundException.of("Mesa", request.mesaId()));

        if (mesa.getEstado() == EstadoMesa.FUERA_DE_SERVICIO) {
            throw new BusinessRuleException("La mesa " + mesa.getNumero() + " no esta disponible");
        }

        Pedido pedido = Pedido.builder()
                .cliente(cliente)
                .mesa(mesa)
                .build();

        for (PedidoItemRequest itemRequest : request.items()) {
            pedido.addItem(construirItem(itemRequest));
        }

        pedido.recalcularTotal();

        return pedidoMapper.toResponse(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse obtenerPorId(Long id) {
        return pedidoMapper.toResponse(buscarPorId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorCliente(Long clienteId) {
        return pedidoRepository.findByClienteId(clienteId).stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorSucursal(Long sucursalId) {
        return pedidoRepository.findByMesa_Sucursal_Id(sucursalId).stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Override
    public PedidoResponse actualizarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = buscarPorId(id);
        validarNoFinalizado(pedido);
        pedido.setEstado(nuevoEstado);
        return pedidoMapper.toResponse(pedidoRepository.save(pedido));
    }

    @Override
    public PedidoResponse cancelar(Long id) {
        Pedido pedido = buscarPorId(id);
        if (pedido.getEstado() == EstadoPedido.ENTREGADO) {
            throw new BusinessRuleException("No se puede cancelar un pedido ya entregado");
        }
        pedido.setEstado(EstadoPedido.CANCELADO);
        return pedidoMapper.toResponse(pedidoRepository.save(pedido));
    }

    private PedidoItem construirItem(PedidoItemRequest itemRequest) {
        Producto producto = productoRepository.findById(itemRequest.productoId())
                .orElseThrow(() -> ResourceNotFoundException.of("Producto", itemRequest.productoId()));

        if (!producto.isDisponible()) {
            throw new BusinessRuleException("El producto '" + producto.getNombre() + "' no esta disponible");
        }

        // El precio se congela al momento del pedido; no se referencia el precio actual del producto.
        return PedidoItem.builder()
                .producto(producto)
                .cantidad(itemRequest.cantidad())
                .precioUnitario(producto.getPrecio())
                .build();
    }

    private void validarNoFinalizado(Pedido pedido) {
        if (ESTADOS_FINALES.contains(pedido.getEstado())) {
            throw new BusinessRuleException("El pedido ya esta en un estado final y no puede modificarse");
        }
    }

    private Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Pedido", id));
    }
}
