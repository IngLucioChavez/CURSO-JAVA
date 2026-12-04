package org.lchavez.patrones.creational.abstractFactory.core;

import java.util.Objects;
//-- Cliente: solo conoce las interfaces de core; no sabe si la red es Visa o MasterCard.
public class CheckoutService {

    private final PaymentNetworkFactory red;

    public CheckoutService(PaymentNetworkFactory red){
        this.red = Objects.requireNonNull(red,"red nula");
    }

    public String pagarConCredito(){
        Card tarjeta = red.createCard();
        PaymentMethod metodo = red.createCredit();
        return String.format("%s %s -> %s",tarjeta.getType(),tarjeta.getCardNumber(),metodo.doPayment());
    }

    public String pagarConDebito(){
        Card tarjeta = red.createCard();
        PaymentMethod metodo = red.createDebit();
        return String.format("%s %s -> %s",tarjeta.getType(),tarjeta.getCardNumber(),metodo.doPayment());
    }

}
