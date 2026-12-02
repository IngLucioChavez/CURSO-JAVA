package org.lchavez.patrones.creational.factoryMethod.creditcard;

import org.lchavez.patrones.creational.factoryMethod.core.Payment;

class CreditCardPayment implements Payment {

    @Override
    public void doPayment() {
        System.out.println("pagando con tarjeta de crédito");
    }
}
