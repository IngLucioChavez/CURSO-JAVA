package org.lchavez.patrones.creational.simpleFactory.concreteClasses;

import org.lchavez.patrones.creational.simpleFactory.interfaces.Payment;
//-- ConcreteProduct: implementación del pago con pago a través de tarjetero de google
public class GooglePayment implements Payment {
    @Override
    public void doPayment() {
        System.out.println("pagando con google pay");
    }
}
