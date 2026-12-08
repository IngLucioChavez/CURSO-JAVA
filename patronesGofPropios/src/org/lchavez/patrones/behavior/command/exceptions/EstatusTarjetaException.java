package org.lchavez.patrones.behavior.command.exceptions;
//-- Comprobada: el estado inválido de la tarjeta es un error de negocio que el llamador debe manejar.
//-- serialVersionUID: Exception es Serializable.
public class EstatusTarjetaException extends Exception {
    public EstatusTarjetaException(String message) {
        super(message);
    }
}
