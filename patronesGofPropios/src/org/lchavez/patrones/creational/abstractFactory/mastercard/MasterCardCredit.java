package org.lchavez.patrones.creational.abstractFactory.mastercard;

import org.lchavez.patrones.creational.abstractFactory.core.PaymentMethod;

//-- Concrete Product: para tipo credito de una Mastercard
//-- Package-private: solo VisaFactory puede hacer new.
class MasterCardCredit implements PaymentMethod {
    @Override
    public String doPayment() {
        return "MASTERCARD CREDIT";
    }
}
