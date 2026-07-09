package com.uca.pncparcialfinalrestaurante.entities.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// A proposito no tiene rol ni sucursalId: el auto-registro publico siempre crea un CLIENTE.
// Si tuviera un campo "rol" aca, cualquiera podria registrarse como ADMINISTRADOR.
public record RegisterRequest(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato valido")
        String email,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, message = "La contrasena debe tener al menos 8 caracteres")
        String password
) {
}
