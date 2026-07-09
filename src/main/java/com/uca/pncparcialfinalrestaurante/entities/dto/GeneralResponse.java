package com.uca.pncparcialfinalrestaurante.entities.dto;

import java.time.LocalDateTime;

// Envoltorio generico para todas las respuestas exitosas de la API, sin importar la entidad.
public record GeneralResponse<T>(
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp
) {

    public static <T> GeneralResponse<T> success(T data) {
        return new GeneralResponse<>(true, null, data, LocalDateTime.now());
    }

    public static <T> GeneralResponse<T> success(String message, T data) {
        return new GeneralResponse<>(true, message, data, LocalDateTime.now());
    }

    public static GeneralResponse<Void> message(String message) {
        return new GeneralResponse<>(true, message, null, LocalDateTime.now());
    }
}
