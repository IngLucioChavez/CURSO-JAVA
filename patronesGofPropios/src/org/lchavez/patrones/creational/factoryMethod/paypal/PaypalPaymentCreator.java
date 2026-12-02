package org.lchavez.patrones.creational.factoryMethod.paypal;

import org.lchavez.patrones.creational.factoryMethod.core.PaymentCreator;
import org.lchavez.patrones.creational.factoryMethod.core.Payment;

public class PaypalPaymentCreator extends PaymentCreator {
    @Override
    protected Payment createPayment() {
        return new PaypalPayment();
    }
}
