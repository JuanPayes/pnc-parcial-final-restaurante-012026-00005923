package com.uca.pncparcialfinalrestaurante.services.auth;

import com.uca.pncparcialfinalrestaurante.entities.dto.request.LoginRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.RefreshRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.request.RegisterRequest;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.AuthResponse;
import com.uca.pncparcialfinalrestaurante.entities.dto.response.UsuarioResponse;

public interface AuthService {

    // Auto-registro publico: siempre crea un usuario con rol CLIENTE.
    UsuarioResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    // Regla de negocio (Opcion C) aplicada aca: si el usuario es ENCARGADO_TURNO y su sesion
    // estuvo inactiva mas de jwt.inactivity-timeout-minutes, el refresh se rechaza y la sesion se cierra.
    AuthResponse refresh(RefreshRequest request);

    void logout(RefreshRequest request);
}
