package org.lchavez.patrones.creational.simpleFactory.exceptions;

public class PaymentFactoryException extends RuntimeException {
    public PaymentFactoryException(String message) {
        super(message);
    }
}
