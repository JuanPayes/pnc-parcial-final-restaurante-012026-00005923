package com.uca.pncparcialfinalrestaurante.entities.dto.response;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        UsuarioResponse usuario
) {
}
