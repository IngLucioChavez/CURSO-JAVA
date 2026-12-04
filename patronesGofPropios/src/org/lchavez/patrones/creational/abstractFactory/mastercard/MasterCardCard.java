package org.lchavez.patrones.creational.abstractFactory.mastercard;

import org.lchavez.patrones.creational.abstractFactory.core.Card;

//-- Concrete Product para una tarjeta Mastercard
//-- Package-private: solo VisaFactory puede hacer new.
class MasterCardCard implements Card {
    @Override
    public String getType() {
        return "MASTERCARD";
    }

    @Override
    public String getCardNumber() {
        return "0000 0000 0000 1459";
    }
}
