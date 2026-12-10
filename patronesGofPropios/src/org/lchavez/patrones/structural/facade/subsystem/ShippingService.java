package org.lchavez.patrones.structural.facade.subsystem;

import java.util.Locale;

//-- SUBSISTEMA: programa el envío; no conoce la fachada.
public class ShippingService {

    public void schedule(String clave){
        //-> Imprime: [Envío] enviando producto [AA1]...
        System.out.println(String.format(Locale.ROOT, "[Envío] enviando producto [%s]...",clave));
    }

}
