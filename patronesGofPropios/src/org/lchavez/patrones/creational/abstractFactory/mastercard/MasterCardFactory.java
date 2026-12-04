package org.lchavez.patrones.creational.abstractFactory.mastercard;

import org.lchavez.patrones.creational.abstractFactory.core.Card;
import org.lchavez.patrones.creational.abstractFactory.core.PaymentMethod;
import org.lchavez.patrones.creational.abstractFactory.core.PaymentNetworkFactory;

//-- Concrete Factory: para crear la tarjeta Mastercard con sus tipos de pago crédito y débito
public class MasterCardFactory implements PaymentNetworkFactory {
    //-- Factory Method
    @Override
    public Card createCard() {
        return new MasterCardCard();
    }

    //-- Factory Method
    @Override
    public PaymentMethod createCredit() {
        return new MasterCardCredit();
    }

    //-- Factory Method
    @Override
    public PaymentMethod createDebit() {
        return new MasterCardDebit();
    }
}
