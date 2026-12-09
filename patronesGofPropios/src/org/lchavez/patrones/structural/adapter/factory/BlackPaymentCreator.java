package org.lchavez.patrones.structural.adapter.factory;

import org.lchavez.patrones.structural.adapter.adapters.SecureAdapter;
import org.lchavez.patrones.structural.adapter.core.Payment;
import org.lchavez.patrones.structural.adapter.legacy.BlackCreditCard;
import org.lchavez.patrones.structural.adapter.legacy.Secure;

//-- Creator concreto: fija la pareja tarjeta Black + nivel A.
public class BlackPaymentCreator extends PaymentCreator {
    @Override
    protected Payment createPayment() {
        //-- Mismo patrón que Gold, pero con BlackCreditCard y payWithSecureLevelA.
        return new SecureAdapter(new BlackCreditCard(), Secure::payWithSecureLevelA);
    }
}
