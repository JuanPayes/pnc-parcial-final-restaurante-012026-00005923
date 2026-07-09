package com.uca.pncparcialfinalrestaurante.controller;

import com.uca.pncparcialfinalrestaurante.entities.dto.GeneralResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.UsuarioRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.UsuarioResponse;
import com.uca.pncparcialfinalrestaurante.security.UsuarioPrincipal;
import com.uca.pncparcialfinalrestaurante.services.usuario.UsuarioService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// La gestion de usuarios (crear encargados/admins, listar, desactivar) es exclusiva de ADMINISTRADOR.
// El auto-registro de un CLIENTE vive aparte, en AuthController (/api/auth/register).
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<List<UsuarioResponse>>> listar() {
        return ResponseEntity.ok(GeneralResponse.success(usuarioService.listar()));
    }

    // Cualquier usuario autenticado puede ver su propio perfil.
    @GetMapping("/me")
    public ResponseEntity<GeneralResponse<UsuarioResponse>> perfil(@AuthenticationPrincipal UsuarioPrincipal principal) {
        UsuarioResponse usuario = usuarioService.obtenerPorId(principal.getUsuario().getId());
        return ResponseEntity.ok(GeneralResponse.success(usuario));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<UsuarioResponse>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(usuarioService.obtenerPorId(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<UsuarioResponse>> crear(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GeneralResponse.success(usuarioService.crear(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<UsuarioResponse>> actualizar(@PathVariable Long id,
                                                                         @Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.ok(GeneralResponse.success(usuarioService.actualizar(id, request)));
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<GeneralResponse<UsuarioResponse>> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(GeneralResponse.success(usuarioService.desactivar(id)));
    }
}
