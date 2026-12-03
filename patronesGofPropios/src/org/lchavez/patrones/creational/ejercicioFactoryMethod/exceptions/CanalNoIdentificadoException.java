package org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions;

//-- Comprobada: el canal llega como dato externo y puede ser inválido.
public class CanalNoIdentificadoException extends Exception {

    //-- serialVersionUID: número de versión de la clase para cuando el objeto se convierte en bytes (serialización).
    //-- Toda excepción es serializable (Throwable lo implementa); este número evita errores al leerla de nuevo si la clase cambió.
    // NOTESE! Sin declararlo, Java lo calcula solo y cualquier cambio en la clase lo modifica.
    private static final long serialVersionUID = 1L;

    public CanalNoIdentificadoException(String message) {
        super(message);
    }
}
