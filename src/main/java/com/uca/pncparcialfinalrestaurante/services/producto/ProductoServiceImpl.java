package com.uca.pncparcialfinalrestaurante.services.producto;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.ProductoRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.ProductoResponse;
import com.uca.pncparcialfinalrestaurante.entities.model.Producto;
import com.uca.pncparcialfinalrestaurante.exceptions.ResourceNotFoundException;
import com.uca.pncparcialfinalrestaurante.helpers.mappers.ProductoMapper;
import com.uca.pncparcialfinalrestaurante.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodos() {
        return productoRepository.findAll().stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarDisponibles() {
        return productoRepository.findByDisponibleTrue().stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        return productoMapper.toResponse(buscarPorId(id));
    }

    @Override
    public ProductoResponse crear(ProductoRequest request) {
        Producto producto = productoMapper.toEntity(request);
        return productoMapper.toResponse(productoRepository.save(producto));
    }

    @Override
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarPorId(id);
        producto.setNombre(request.nombre());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        if (request.disponible() != null) {
            producto.setDisponible(request.disponible());
        }
        return productoMapper.toResponse(productoRepository.save(producto));
    }

    @Override
    public ProductoResponse desactivar(Long id) {
        Producto producto = buscarPorId(id);
        producto.setDisponible(false);
        return productoMapper.toResponse(productoRepository.save(producto));
    }

    private Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Producto", id));
    }
}
