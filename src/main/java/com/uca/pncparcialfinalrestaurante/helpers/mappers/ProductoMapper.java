package com.uca.pncparcialfinalrestaurante.helpers.mappers;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.ProductoRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.ProductoResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public Producto toEntity(ProductoRequest request) {
        return Producto.builder()
                .nombre(request.nombre())
                .descripcion(request.descripcion())
                .precio(request.precio())
                .disponible(request.disponible() == null || request.disponible())
                .build();
    }

    public ProductoResponse toResponse(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.isDisponible()
        );
    }
}
