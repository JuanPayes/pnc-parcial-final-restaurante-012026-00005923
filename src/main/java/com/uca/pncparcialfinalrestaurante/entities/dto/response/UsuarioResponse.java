package com.uca.pncparcialfinalrestaurante.entities.dto.response;

import com.uca.pncparcialfinalrestaurante.helpers.enums.Rol;

import java.time.LocalDateTime;

// Nunca incluye el password: solo se expone lo necesario para la capa de presentacion.
public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        Rol rol,
        Long sucursalId,
        String sucursalNombre,
        boolean activo,
        LocalDateTime fechaCreacion
) {
}
