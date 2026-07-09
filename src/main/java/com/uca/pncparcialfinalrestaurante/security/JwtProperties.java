package com.uca.pncparcialfinalrestaurante.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        long accessTokenExpirationMs,
        long refreshTokenExpirationMs,
        // Regla de negocio (Opcion C): minutos sin actividad tras los cuales se cierra
        // automaticamente la sesion (refresh token) de un Encargado de turno.
        long inactivityTimeoutMinutes
) {
}
