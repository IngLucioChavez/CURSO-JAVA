package org.lchavez.patrones.creational.abstractFactory.visa;

import org.lchavez.patrones.creational.abstractFactory.core.Card;
import org.lchavez.patrones.creational.abstractFactory.core.PaymentMethod;
import org.lchavez.patrones.creational.abstractFactory.core.PaymentNetworkFactory;

//-- Concrete Factory: para crear la red de objetos para una tarjeta Visa y sus métodos de pago Crédito y Débito
public class VisaFactory implements PaymentNetworkFactory {
    //-- Factory Method
    @Override
    public Card createCard() {
        return new VisaCard();
    }

    //-- Factory Method
    @Override
    public PaymentMethod createCredit() {
        return new VisaCredit();
    }

    //-- Factory Method
    @Override
    public PaymentMethod createDebit() {
        return new VisaDebit();
    }
}
