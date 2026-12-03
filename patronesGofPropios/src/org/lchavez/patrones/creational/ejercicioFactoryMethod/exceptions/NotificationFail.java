package org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions;

//-- Comprobada: un fallo de entrega es esperable y el llamador puede reintentar.
//-- Comprobada o no solo cambia si el compilador obliga a manejarla; ambas se lanzan en ejecución.
public class NotificationFail extends Exception {
    public NotificationFail(String message) {
        super(message);
    }
}
