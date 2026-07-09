package com.uca.pncparcialfinalrestaurante.controller;

import com.uca.pncparcialfinalrestaurante.entities.dto.GeneralResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.PedidoItemRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.PedidoItemResponse;
import com.uca.pncparcialfinalrestaurante.services.pedidoItem.PedidoItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// La tabla de permisos solo le da al Cliente crear/ver/cancelar el pedido completo, no editar
// items de forma independiente; por eso agregar/actualizar/eliminar items queda restringido
// a ADMINISTRADOR y al Encargado de turno de esa sucursal. Ver la lista si se hereda del pedido.
@RestController
@RequestMapping("/api/pedidos/{pedidoId}/items")
@RequiredArgsConstructor
public class PedidoItemController {

    private final PedidoItemService pedidoItemService;

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') "
            + "or (hasRole('ENCARGADO_TURNO') and @pedidoSecurity.esDeSuSucursal(#pedidoId, principal)) "
            + "or (hasRole('CLIENTE') and @pedidoSecurity.esDelCliente(#pedidoId, principal))")
    public ResponseEntity<GeneralResponse<List<PedidoItemResponse>>> listar(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(GeneralResponse.success(pedidoItemService.listarPorPedido(pedidoId)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') or (hasRole('ENCARGADO_TURNO') and @pedidoSecurity.esDeSuSucursal(#pedidoId, principal))")
    public ResponseEntity<GeneralResponse<PedidoItemResponse>> agregar(@PathVariable Long pedidoId,
                                                                         @Valid @RequestBody PedidoItemRequest request) {
        PedidoItemResponse item = pedidoItemService.agregar(pedidoId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(GeneralResponse.success(item));
    }

    @PatchMapping("/{itemId}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or (hasRole('ENCARGADO_TURNO') and @pedidoSecurity.itemEsDeSuSucursal(#itemId, principal))")
    public ResponseEntity<GeneralResponse<PedidoItemResponse>> actualizarCantidad(@PathVariable Long pedidoId,
                                                                                    @PathVariable Long itemId,
                                                                                    @RequestParam Integer cantidad) {
        return ResponseEntity.ok(GeneralResponse.success(pedidoItemService.actualizarCantidad(itemId, cantidad)));
    }

    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or (hasRole('ENCARGADO_TURNO') and @pedidoSecurity.itemEsDeSuSucursal(#itemId, principal))")
    public ResponseEntity<Void> eliminar(@PathVariable Long pedidoId, @PathVariable Long itemId) {
        pedidoItemService.eliminar(itemId);
        return ResponseEntity.noContent().build();
    }
}
