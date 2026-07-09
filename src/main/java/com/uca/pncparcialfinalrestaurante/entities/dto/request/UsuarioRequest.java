package com.uca.pncparcialfinalrestaurante.entities.dto.request;

import com.uca.pncparcialfinalrestaurante.helpers.enums.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato valido")
        String email,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, message = "La contrasena debe tener al menos 8 caracteres")
        String password,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        // Obligatorio unicamente cuando rol = ENCARGADO_TURNO; se valida en la capa de servicio.
        Long sucursalId
) {
}
