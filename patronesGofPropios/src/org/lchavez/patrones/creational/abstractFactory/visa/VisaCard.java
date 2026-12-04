package org.lchavez.patrones.creational.abstractFactory.visa;

import org.lchavez.patrones.creational.abstractFactory.core.Card;

//-- Concrete Product: para una tarjeta Visa
//-- Package-private: solo VisaFactory puede hacer new.
class VisaCard implements Card {
    @Override
    public String getType() {
        return "VISA";
    }

    @Override
    public String getCardNumber() {
        return "0000 0000 0000 1234";
    }
}
