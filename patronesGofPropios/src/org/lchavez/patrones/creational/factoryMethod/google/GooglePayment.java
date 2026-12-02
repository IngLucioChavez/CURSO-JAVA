package org.lchavez.patrones.creational.factoryMethod.google;

import org.lchavez.patrones.creational.factoryMethod.core.Payment;

class GooglePayment implements Payment {
    @Override
    public void doPayment() {
        System.out.println("pagando con google pay");
    }
}
