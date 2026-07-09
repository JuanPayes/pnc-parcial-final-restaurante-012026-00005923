package com.uca.pncparcialfinalrestaurante.controller;

import com.uca.pncparcialfinalrestaurante.entities.dto.GeneralResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.PedidoRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.PedidoResponse;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoPedido;
import com.uca.pncparcialfinalrestaurante.security.UsuarioPrincipal;
import com.uca.pncparcialfinalrestaurante.services.pedido.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    // El clienteId nunca viaja en el body: siempre se toma del JWT autenticado,
    // para que un cliente no pueda crear un pedido a nombre de otro.
    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<GeneralResponse<PedidoResponse>> crear(@AuthenticationPrincipal UsuarioPrincipal principal,
                                                                   @Valid @RequestBody PedidoRequest request) {
        PedidoResponse pedido = pedidoService.crear(principal.getUsuario().getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(GeneralResponse.success(pedido));
    }

    @GetMapping("/mios")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<GeneralResponse<List<PedidoResponse>>> listarMios(
            @AuthenticationPrincipal UsuarioPrincipal principal) {
        List<PedidoResponse> pedidos = pedidoService.listarPorCliente(principal.getUsuario().getId());
        return ResponseEntity.ok(GeneralResponse.success(pedidos));
    }

    @GetMapping("/sucursal/{sucursalId}")
    @PreAuthorize("hasRole('ADMINISTRADOR') "
            + "or (hasRole('ENCARGADO_TURNO') and principal.usuario.sucursal != null and principal.usuario.sucursal.id == #sucursalId)")
    public ResponseEntity<GeneralResponse<List<PedidoResponse>>> listarPorSucursal(@PathVariable Long sucursalId) {
        return ResponseEntity.ok(GeneralResponse.success(pedidoService.listarPorSucursal(sucursalId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') "
            + "or (hasRole('ENCARGADO_TURNO') and @pedidoSecurity.esDeSuSucursal(#id, principal)) "
            + "or (hasRole('CLIENTE') and @pedidoSecurity.esDelCliente(#id, principal))")
    public ResponseEntity<GeneralResponse<PedidoResponse>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(pedidoService.obtenerPorId(id)));
    }

    // Confirmar/avanzar el estado de un pedido es tarea de gestion (Administrador/Encargado),
    // el Cliente segun la tabla de permisos solo puede crear, ver y cancelar.
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR') or (hasRole('ENCARGADO_TURNO') and @pedidoSecurity.esDeSuSucursal(#id, principal))")
    public ResponseEntity<GeneralResponse<PedidoResponse>> actualizarEstado(@PathVariable Long id,
                                                                              @RequestParam EstadoPedido estado) {
        return ResponseEntity.ok(GeneralResponse.success(pedidoService.actualizarEstado(id, estado)));
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('ADMINISTRADOR') "
            + "or (hasRole('ENCARGADO_TURNO') and @pedidoSecurity.esDeSuSucursal(#id, principal)) "
            + "or (hasRole('CLIENTE') and @pedidoSecurity.esDelCliente(#id, principal))")
    public ResponseEntity<GeneralResponse<PedidoResponse>> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(pedidoService.cancelar(id)));
    }
}
