package org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions;

//-- Comprobada: un fallo de entrega es esperable y el llamador puede reintentar.
//-- Comprobada o no solo cambia si el compilador obliga a manejarla; ambas se lanzan en ejecución.
public class NotificationFail extends Exception {
    //-- serialVersionUID: ver nota en CanalNoIdentificadoException.
    private static final long serialVersionUID = 1L;

    public NotificationFail(String message) {
        super(message);
    }
    public NotificationFail(String message, Throwable causa) {
        super(message,causa);
    }
}
