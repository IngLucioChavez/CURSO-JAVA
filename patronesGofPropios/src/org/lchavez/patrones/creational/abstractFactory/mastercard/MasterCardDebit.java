package org.lchavez.patrones.creational.abstractFactory.mastercard;

import org.lchavez.patrones.creational.abstractFactory.core.PaymentMethod;

//-- Concrete Product: de tipo débito para una mastercard
//-- Package-private: solo VisaFactory puede hacer new.
class MasterCardDebit implements PaymentMethod {
    @Override
    public String doPayment() {
        return "MASTERCARD DEBIT";
    }
}
