package org.lchavez.patrones.creational.simpleFactory.configuration;

import org.lchavez.patrones.creational.simpleFactory.PaymentFactory;
import org.lchavez.patrones.creational.simpleFactory.concreteClasses.CardPayment;
import org.lchavez.patrones.creational.simpleFactory.concreteClasses.CreditCardPayment;
import org.lchavez.patrones.creational.simpleFactory.concreteClasses.GooglePayment;
import org.lchavez.patrones.creational.simpleFactory.tipos.TypePayment;

public final class PaymentFactoryConfig {

    private PaymentFactoryConfig() {}

    // NOTESE! Esta clase es el ÚNICO lugar que conoce las clases concretas (raíz de composición).
    //-- Para agregar un método de pago nuevo solo se añade una línea .register(...) aquí; PaymentFactory no cambia.
    //-- OJO: ()-> CardPayment::new compila pero devuelve un Payment que no hace nada (Payment es interfaz funcional).
    //-- Correcto: CardPayment::new
    public static PaymentFactory defaultFactory() {
        return new PaymentFactory()
                .register(TypePayment.CARD, CardPayment::new)
                .register(TypePayment.CREDIT_CARD, CreditCardPayment::new)
                .register(TypePayment.GOOGLEPAY, GooglePayment::new);
    }

}
