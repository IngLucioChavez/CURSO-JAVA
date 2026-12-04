package org.lchavez.patrones.creational.abstractFactory.visa;

import org.lchavez.patrones.creational.abstractFactory.core.PaymentMethod;

//-- Concrete Product: para tipo de pago Credito de una visa
//-- Package-private: solo VisaFactory puede hacer new.
class VisaCredit implements PaymentMethod {
    @Override
    public String doPayment() {
        return "CREDIT VISA";
    }
}
