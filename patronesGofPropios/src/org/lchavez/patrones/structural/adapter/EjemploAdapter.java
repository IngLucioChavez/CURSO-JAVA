package org.lchavez.patrones.structural.adapter;

import org.lchavez.patrones.structural.adapter.factory.BlackPaymentCreator;
import org.lchavez.patrones.structural.adapter.factory.GoldPaymentCreator;
import org.lchavez.patrones.structural.adapter.factory.PaymentCreator;

public class EjemploAdapter {
    public static void main(String[] args) {

        //-- El cliente depende de PaymentCreator, no de las tarjetas ni del Adapter.
        PaymentCreator gold = new GoldPaymentCreator();
        PaymentCreator black = new BlackPaymentCreator();

        //-> Imprime: pagando con seguridad baja(Z) y luego pagando con seguridad alta(A).
        //-- Flujo: pay() → createPayment() (Factory) → SecureAdapter.pay() → método de Secure (Adaptee).
        gold.pay();
        black.pay();

    }
}
