package com.uca.pncparcialfinalrestaurante.exceptions;

// Violacion de una regla de negocio (ej. mesa sin capacidad suficiente, producto no disponible,
// transicion de estado de pedido invalida). No es un error de validacion de formato, sino de logica de negocio.
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
