package com.uca.pncparcialfinalrestaurante.helpers.mappers;

import com.uca.pncparcialfinalrestaurante.entities.dto.response.PedidoItemResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.PedidoResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Pedido;
import com.uca.pncparcialfinalrestaurante.entities.model.PedidoItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoMapper {

    // No se expone un toEntity(): construir un Pedido implica resolver productos, congelar precios
    // y calcular el total, lo cual es logica de negocio y le corresponde a la capa de servicio.
    public PedidoResponse toResponse(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNombre(),
                pedido.getMesa().getId(),
                pedido.getMesa().getNumero(),
                pedido.getSucursal().getId(),
                pedido.getSucursal().getNombre(),
                pedido.getEstado(),
                toItemResponses(pedido.getItems()),
                pedido.getTotal(),
                pedido.getFechaCreacion(),
                pedido.getFechaActualizacion()
        );
    }

    public List<PedidoItemResponse> toItemResponses(List<PedidoItem> items) {
        return items.stream().map(this::toItemResponse).toList();
    }

    public PedidoItemResponse toItemResponse(PedidoItem item) {
        return new PedidoItemResponse(
                item.getId(),
                item.getProducto().getId(),
                item.getProducto().getNombre(),
                item.getCantidad(),
                item.getPrecioUnitario(),
                item.getSubtotal()
        );
    }
}
