package com.uca.pncparcialfinalrestaurante.exceptions;

// Se lanza cuando se intenta crear un recurso que viola una restriccion de unicidad
// (ej. email de usuario ya registrado, numero de mesa repetido en la misma sucursal).
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
