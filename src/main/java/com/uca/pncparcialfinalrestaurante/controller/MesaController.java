package com.uca.pncparcialfinalrestaurante.controller;

import com.uca.pncparcialfinalrestaurante.entities.dto.GeneralResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.MesaRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.MesaResponse;
import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoMesa;
import com.uca.pncparcialfinalrestaurante.services.mesa.MesaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Autorizacion hibrida: rutas de solo lectura por sucursalId comparan directamente contra
// principal.usuario.sucursal (path-based, sin ir a BD). Las que operan sobre una mesa ya
// existente (actualizar/cambiar estado) usan @mesaSecurity, que si consulta la BD para
// resolver la sucursal real de esa mesa antes de comparar.
@RestController
@RequestMapping("/api/mesas")
@RequiredArgsConstructor
public class MesaController {

    private final MesaService mesaService;

    @GetMapping("/sucursal/{sucursalId}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'CLIENTE') "
            + "or (hasRole('ENCARGADO_TURNO') and principal.usuario.sucursal != null and principal.usuario.sucursal.id == #sucursalId)")
    public ResponseEntity<GeneralResponse<List<MesaResponse>>> listarPorSucursal(@PathVariable Long sucursalId) {
        return ResponseEntity.ok(GeneralResponse.success(mesaService.listarPorSucursal(sucursalId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GeneralResponse<MesaResponse>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(mesaService.obtenerPorId(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') "
            + "or (hasRole('ENCARGADO_TURNO') and principal.usuario.sucursal != null and principal.usuario.sucursal.id == #request.sucursalId())")
    public ResponseEntity<GeneralResponse<MesaResponse>> crear(@Valid @RequestBody MesaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GeneralResponse.success(mesaService.crear(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') "
            + "or (hasRole('ENCARGADO_TURNO') and @mesaSecurity.esDeSuSucursal(#id, principal) "
            + "and principal.usuario.sucursal.id == #request.sucursalId())")
    public ResponseEntity<GeneralResponse<MesaResponse>> actualizar(@PathVariable Long id,
                                                                      @Valid @RequestBody MesaRequest request) {
        return ResponseEntity.ok(GeneralResponse.success(mesaService.actualizar(id, request)));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR') or (hasRole('ENCARGADO_TURNO') and @mesaSecurity.esDeSuSucursal(#id, principal))")
    public ResponseEntity<GeneralResponse<MesaResponse>> cambiarEstado(@PathVariable Long id,
                                                                         @RequestParam EstadoMesa estado) {
        return ResponseEntity.ok(GeneralResponse.success(mesaService.cambiarEstado(id, estado)));
    }
}
