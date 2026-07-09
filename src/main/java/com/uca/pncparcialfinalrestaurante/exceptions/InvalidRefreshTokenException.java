package com.uca.pncparcialfinalrestaurante.exceptions;

import org.springframework.security.core.AuthenticationException;

// Cubre todos los casos en que un refresh token no sirve para renovar la sesion:
// firma/formato invalido, no es de tipo REFRESH, sesion no existe, revocada, expirada,
// o (Opcion C) cerrada automaticamente por inactividad de un Encargado de turno.
public class InvalidRefreshTokenException extends AuthenticationException {

    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}
