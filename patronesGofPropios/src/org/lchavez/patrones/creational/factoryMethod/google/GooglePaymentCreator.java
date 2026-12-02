package org.lchavez.patrones.creational.factoryMethod.google;

import org.lchavez.patrones.creational.factoryMethod.core.PaymentCreator;
import org.lchavez.patrones.creational.factoryMethod.core.Payment;

public class GooglePaymentCreator extends PaymentCreator {
    @Override
    protected Payment createPayment() {
        return new GooglePayment();
    }
}
