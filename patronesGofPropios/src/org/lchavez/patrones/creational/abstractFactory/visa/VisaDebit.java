package org.lchavez.patrones.creational.abstractFactory.visa;

import org.lchavez.patrones.creational.abstractFactory.core.PaymentMethod;

//-- Concrete Product: tipo de pago débito para una visa
//-- Package-private: solo VisaFactory puede hacer new.
class VisaDebit implements PaymentMethod {
    @Override
    public String doPayment() {
        return "DEBIT VISA";
    }
}
