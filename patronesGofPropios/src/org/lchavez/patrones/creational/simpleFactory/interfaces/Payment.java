package org.lchavez.patrones.creational.simpleFactory.interfaces;

public interface Payment {
    //-- Contrato común de todas las formas de pago (rol "Product" en el patrón).
    //-- El cliente depende de esta abstracción y nunca de las clases concretas.
    void doPayment();
}
