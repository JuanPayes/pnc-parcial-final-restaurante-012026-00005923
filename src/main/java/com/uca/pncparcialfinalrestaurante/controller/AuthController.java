package com.uca.pncparcialfinalrestaurante.controller;

import com.uca.pncparcialfinalrestaurante.entities.dto.GeneralResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.LoginRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.RefreshRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.RegisterRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.AuthResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.UsuarioResponse;
import com.uca.pncparcialfinalrestaurante.services.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<GeneralResponse<UsuarioResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UsuarioResponse usuario = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GeneralResponse.success("Usuario registrado correctamente", usuario));
    }

    @PostMapping("/login")
    public ResponseEntity<GeneralResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(GeneralResponse.success(authService.login(request)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<GeneralResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(GeneralResponse.success(authService.refresh(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }
}
