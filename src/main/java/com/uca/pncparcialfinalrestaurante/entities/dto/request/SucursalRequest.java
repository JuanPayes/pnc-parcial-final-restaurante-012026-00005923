package com.uca.pncparcialfinalrestaurante.entities.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SucursalRequest(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "La direccion es obligatoria")
        String direccion,

        String telefono
) {
}
