package org.lchavez.patrones.creational.abstractFactory.core;

//-- Abstract Product tipo Tarjeta
public interface Card {
    String getType();
    //-- Dato falso solo para el ejercicio; en producción se enmascara (PCI).
    String getCardNumber();
}
