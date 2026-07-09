package com.uca.pncparcialfinalrestaurante.controller;

import com.uca.pncparcialfinalrestaurante.entities.dto.GeneralResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.ProductoRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.ProductoResponse;
import com.uca.pncparcialfinalrestaurante.services.producto.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    // El "menu" que ve cualquier usuario autenticado (incluido el cliente al armar un pedido).
    @GetMapping("/disponibles")
    public ResponseEntity<GeneralResponse<List<ProductoResponse>>> listarDisponibles() {
        return ResponseEntity.ok(GeneralResponse.success(productoService.listarDisponibles()));
    }

    // El catalogo completo (incluye no disponibles) es solo para gestion administrativa.
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<List<ProductoResponse>>> listarTodos() {
        return ResponseEntity.ok(GeneralResponse.success(productoService.listarTodos()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GeneralResponse<ProductoResponse>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(productoService.obtenerPorId(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<ProductoResponse>> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GeneralResponse.success(productoService.crear(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<ProductoResponse>> actualizar(@PathVariable Long id,
                                                                          @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(GeneralResponse.success(productoService.actualizar(id, request)));
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<ProductoResponse>> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(productoService.desactivar(id)));
    }
}
