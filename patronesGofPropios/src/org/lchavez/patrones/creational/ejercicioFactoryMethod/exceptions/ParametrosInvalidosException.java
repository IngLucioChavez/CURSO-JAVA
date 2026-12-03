package org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions;
//-- No comprobada: una configuración inválida es un error del programador.
public class ParametrosInvalidosException extends RuntimeException {
    public ParametrosInvalidosException(String message) {
        super(message);
    }
}
