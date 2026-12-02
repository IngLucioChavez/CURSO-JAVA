package org.lchavez.patrones.creational.simpleFactory.concreteClasses;

import org.lchavez.patrones.creational.simpleFactory.interfaces.Payment;
//-- ConcreteProduct: implementación del pago con tarjeta de débito
public class CardPayment implements Payment {
    @Override
    public void doPayment() {
        System.out.println("pagando con tarjeta débito");
    }
}
