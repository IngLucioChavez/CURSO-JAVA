package org.lchavez.patrones.structural.facade.subsystem;

import java.util.Locale;

//-- SUBSISTEMA: cobra; no conoce la fachada ni el resto de servicios.
public class PaymentService {

    // NOTESE!
    //-- double se usa solo por simplicidad. En dinero real se usa BigDecimal: double produce errores de redondeo (0.1 + 0.2 != 0.3).
    public void charge(double price){
        //-- %,.2f con Locale.ROOT: separador de miles y 2 decimales, igual en cualquier sistema.
        //-> Imprime: [Pago] pagando $5,463.23...
        System.out.println(String.format(Locale.ROOT,"[Pago] pagando $%,.2f...",price));
    }

}
