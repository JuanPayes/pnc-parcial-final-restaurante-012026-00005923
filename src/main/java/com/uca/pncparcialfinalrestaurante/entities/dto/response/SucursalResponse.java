package com.uca.pncparcialfinalrestaurante.entities.dto.response;

import java.time.LocalDateTime;

public record SucursalResponse(
        Long id,
        String nombre,
        String direccion,
        String telefono,
        boolean activa,
        LocalDateTime fechaCreacion
) {
}
