package org.lchavez.patrones.creational.factoryMethod.paypal;

import org.lchavez.patrones.creational.factoryMethod.core.Payment;

class PaypalPayment implements Payment {
    @Override
    public void doPayment() {
        System.out.println("pagando con paypal");
    }
}
