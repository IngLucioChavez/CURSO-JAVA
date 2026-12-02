package org.lchavez.patrones.creational.factoryMethod.creditcard;

import org.lchavez.patrones.creational.factoryMethod.core.PaymentCreator;
import org.lchavez.patrones.creational.factoryMethod.core.Payment;

public class CreditCardPaymentCreator extends PaymentCreator {
    @Override
    protected Payment createPayment() {
        return new CreditCardPayment();
    }
}
