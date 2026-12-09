package org.lchavez.patrones.structural.adapter.factory;

import org.lchavez.patrones.structural.adapter.adapters.SecureAdapter;
import org.lchavez.patrones.structural.adapter.core.Payment;
import org.lchavez.patrones.structural.adapter.legacy.GoldCreditCard;
import org.lchavez.patrones.structural.adapter.legacy.Secure;

//-- Creator concreto: fija la pareja tarjeta Gold + nivel Z para que el cliente no se equivoque.
public class GoldPaymentCreator extends PaymentCreator {
    @Override
    protected Payment createPayment() {
        // NOTESE!
        //-- Aquí se crea el ADAPTER: envuelve la tarjeta (Adaptee) y la referencia a payWithSecureLevelZ.
        //-- Se devuelve como Payment: el Adapter queda oculto detrás del Factory Method.
        return new SecureAdapter(new GoldCreditCard(), Secure::payWithSecureLevelZ);
    }
}
