package com.uca.pncparcialfinalrestaurante.exceptions;

// Se lanza cuando un usuario autenticado intenta una operacion fuera de su alcance de autorizacion
// (ej. un Encargado de turno intentando modificar un pedido de otra sucursal).
public class ForbiddenOperationException extends RuntimeException {

    public ForbiddenOperationException(String message) {
        super(message);
    }
}
