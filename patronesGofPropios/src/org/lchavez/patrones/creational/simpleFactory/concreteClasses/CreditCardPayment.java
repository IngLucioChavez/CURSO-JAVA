package org.lchavez.patrones.creational.simpleFactory.concreteClasses;

import org.lchavez.patrones.creational.simpleFactory.interfaces.Payment;
//-- ConcreteProduct: implementación del pago con tarjeta de crédito
public class CreditCardPayment implements Payment {

    @Override
    public void doPayment() {
        System.out.println("pagando con tarjeta de crédito");
    }
}
