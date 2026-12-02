package org.lchavez.patrones.creational.simpleFactory;

import org.lchavez.patrones.creational.simpleFactory.configuration.PaymentFactoryConfig;
import org.lchavez.patrones.creational.simpleFactory.exceptions.PaymentFactoryException;
import org.lchavez.patrones.creational.simpleFactory.tipos.TypePayment;

public class EjemploSimpleFactory {
    public static void main(String[] args) {

        // NOTESE! El main no importa ninguna clase concreta (CardPayment, GooglePayment...):
        //-- solo conoce la fábrica y su configuración.
        //-- El catch es solo demostrativo: un tipo sin registrar es un error del programador y en producción no se atrapa.

        PaymentFactory fabrica = PaymentFactoryConfig.defaultFactory();
        fabrica.buildPayment(TypePayment.CREDIT_CARD).doPayment(); //-> pagando con tarjeta de crédito

        try {
            fabrica.buildPayment(TypePayment.PAYPAL);
        } catch (PaymentFactoryException e) {
            System.out.println(e.getMessage()); //-> Tipo de pago no soportado: PAYPAL
        }


    }
}
