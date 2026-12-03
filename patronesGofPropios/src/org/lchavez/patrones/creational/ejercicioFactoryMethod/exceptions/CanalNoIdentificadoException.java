package org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions;

//-- Comprobada: el canal llega como dato externo y puede ser inválido.
public class CanalNoIdentificadoException extends Exception {
    public CanalNoIdentificadoException(String message) {
        super(message);
    }
}
