package org.lchavez.patrones.creational.abstractFactory;

import org.lchavez.patrones.creational.abstractFactory.core.CheckoutService;
import org.lchavez.patrones.creational.abstractFactory.core.PaymentNetworkFactory;
import org.lchavez.patrones.creational.abstractFactory.exceptions.RedNoExistenteException;
import org.lchavez.patrones.creational.abstractFactory.mastercard.MasterCardFactory;
import org.lchavez.patrones.creational.abstractFactory.visa.VisaFactory;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

public class EjemploAbstractFactory {

    //-- Map.of: Java 9+; en Java 8 se usa un bloque static con HashMap.
    //-- Único Simple Factory: traduce un texto (configuración) a una fábrica. El patrón vive en core/ y en las fábricas concretas.
    private static final Map<String, Supplier<PaymentNetworkFactory>> REDES = Map.of(
            "VISA",VisaFactory::new,
            "MASTERCARD", MasterCardFactory::new
    );

    public static void main(String[] args) {

        CheckoutService visa = new CheckoutService(resolveRed("VISA"));
        System.out.println(visa.pagarConCredito());
        //-> VISA 0000 0000 0000 1234 -> CREDIT VISA
        System.out.println(visa.pagarConDebito());
        //-> VISA 0000 0000 0000 1234 -> DEBIT VISA

        CheckoutService mastercard = new CheckoutService(resolveRed("MASTERCARD"));
        System.out.println(mastercard.pagarConDebito());
        //-> MASTERCARD 0000 0000 0000 1459 -> MASTERCARD DEBIT
        System.out.println(mastercard.pagarConCredito());
        //-> MASTERCARD 0000 0000 0000 1459 -> MASTERCARD CREDIT

    }
    //-- actúa como Proveedor Simple Factory a través de un parámetro
    private static PaymentNetworkFactory resolveRed(String red){

        if( red == null || red.trim().isEmpty() )
            //-- formatted(): Java 15+; en Java 8, String.format.
            throw new RedNoExistenteException("Red [%s] vacía o nula".formatted(red));

        Supplier<PaymentNetworkFactory> proveedor = REDES.get(red.trim().toUpperCase(Locale.ROOT));

        if( proveedor == null )
            //-- formatted(): Java 15+; en Java 8, String.format.
            throw new RedNoExistenteException("Red [%s] no existe".formatted(red));

        return proveedor.get();

    }

}
