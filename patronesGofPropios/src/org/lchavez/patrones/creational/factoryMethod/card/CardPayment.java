package org.lchavez.patrones.creational.factoryMethod.card;

import org.lchavez.patrones.creational.factoryMethod.core.Payment;

class CardPayment implements Payment {
    @Override
    public void doPayment() {
        System.out.println("pagando con tarjeta débito");
    }
}
