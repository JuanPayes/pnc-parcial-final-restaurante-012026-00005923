package com.uca.pncparcialfinalrestaurante.entities.dto.request;

import com.uca.pncparcialfinalrestaurante.helpers.enums.EstadoMesa;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MesaRequest(

        @NotNull(message = "El numero de mesa es obligatorio")
        @Positive(message = "El numero de mesa debe ser positivo")
        Integer numero,

        @NotNull(message = "La capacidad es obligatoria")
        @Positive(message = "La capacidad debe ser positiva")
        Integer capacidad,

        // Opcional: si no se envia, se asume DISPONIBLE.
        EstadoMesa estado,

        @NotNull(message = "La sucursal es obligatoria")
        Long sucursalId
) {
}
