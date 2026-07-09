package com.uca.pncparcialfinalrestaurante.services.producto;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.ProductoRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.ProductoResponse;

import java.util.List;

public interface ProductoService {

    List<ProductoResponse> listarTodos();

    List<ProductoResponse> listarDisponibles();

    ProductoResponse obtenerPorId(Long id);

    ProductoResponse crear(ProductoRequest request);

    ProductoResponse actualizar(Long id, ProductoRequest request);

    // No se elimina fisicamente: PedidoItem referencia el producto, asi que solo se marca no disponible.
    ProductoResponse desactivar(Long id);
}
