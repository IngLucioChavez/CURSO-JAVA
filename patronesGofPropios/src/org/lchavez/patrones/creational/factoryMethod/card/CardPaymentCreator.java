package org.lchavez.patrones.creational.factoryMethod.card;

import org.lchavez.patrones.creational.factoryMethod.core.PaymentCreator;
import org.lchavez.patrones.creational.factoryMethod.core.Payment;

public class CardPaymentCreator extends PaymentCreator {
    @Override
    protected Payment createPayment() {
        return new CardPayment();
    }
}
