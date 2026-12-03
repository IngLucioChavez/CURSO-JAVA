package org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions;

//-- No comprobada: una configuración inválida es un error del programador.
public class ParametrosInvalidosException extends RuntimeException {
    //-- serialVersionUID: ver nota en CanalNoIdentificadoException.
    private static final long serialVersionUID = 1L;

    public ParametrosInvalidosException(String message) {
        super(message);
    }
}
