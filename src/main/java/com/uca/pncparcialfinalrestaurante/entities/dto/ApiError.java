package com.uca.pncparcialfinalrestaurante.entities.dto;

import java.time.LocalDateTime;
import java.util.List;

// Formato uniforme de error para toda la API (usado por el manejador global de excepciones).
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, null);
    }

    public static ApiError of(int status, String error, String message, String path, List<String> details) {
        return new ApiError(LocalDateTime.now(), status, error, message, path, details);
    }
}
