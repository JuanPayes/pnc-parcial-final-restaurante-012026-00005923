package com.uca.pncparcialfinalrestaurante.controller;

import com.uca.pncparcialfinalrestaurante.entities.dto.GeneralResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.SucursalRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.SucursalResponse;
import com.uca.pncparcialfinalrestaurante.services.sucursal.SucursalService;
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

// Lectura: cualquier usuario autenticado (un cliente necesita ver sucursales para elegir donde pedir).
// Escritura: solo ADMINISTRADOR (crear/gestionar sucursales no es tarea de un Encargado de turno).
@RestController
@RequestMapping("/api/sucursales")
@RequiredArgsConstructor
public class SucursalController {

    private final SucursalService sucursalService;

    @GetMapping
    public ResponseEntity<GeneralResponse<List<SucursalResponse>>> listar() {
        return ResponseEntity.ok(GeneralResponse.success(sucursalService.listar()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GeneralResponse<SucursalResponse>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(sucursalService.obtenerPorId(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<SucursalResponse>> crear(@Valid @RequestBody SucursalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GeneralResponse.success(sucursalService.crear(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<SucursalResponse>> actualizar(@PathVariable Long id,
                                                                          @Valid @RequestBody SucursalRequest request) {
        return ResponseEntity.ok(GeneralResponse.success(sucursalService.actualizar(id, request)));
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<SucursalResponse>> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(sucursalService.desactivar(id)));
    }
}
