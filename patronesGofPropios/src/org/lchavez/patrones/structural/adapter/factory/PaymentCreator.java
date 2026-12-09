package org.lchavez.patrones.structural.adapter.factory;

import org.lchavez.patrones.structural.adapter.core.Payment;

import java.util.Objects;

//-- FACTORY METHOD (Creator): el cliente solo conoce esta clase; no sabe qué tarjeta ni qué adaptador se usa.
public abstract class PaymentCreator {

    //-- Factory Method: cada subclase decide qué Payment crear (aquí, un Adapter ya armado).
    protected abstract Payment createPayment();

    //-- Método plantilla final: siempre pide el Payment al factory method y lo usa. Nadie puede saltarse la validación.
    public final void pay(){
        // NOTESE!
        //-- El tipo es Payment (Target): el cliente no sabe que por dentro hay un Adapter.
        Payment payment = Objects.requireNonNull(createPayment(),"tarjeta con nivel nula");
        //-> Llama al Adapter, que traduce al Adaptee.
        payment.pay();
    }

}
