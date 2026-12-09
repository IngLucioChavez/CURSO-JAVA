package org.lchavez.patrones.structural.adapter.adapters;

import org.lchavez.patrones.structural.adapter.core.Payment;
import org.lchavez.patrones.structural.adapter.legacy.Secure;

import java.util.Objects;
import java.util.function.Consumer;

//-- ADAPTER: implementa Payment (lo que el cliente espera) y traduce a Secure (lo que existe).
public class SecureAdapter implements Payment {

    //-- Composición: envuelve el Adaptee, no hereda de él.
    private final Secure secure;
    // NOTESE!
    //-- Guarda QUÉ método de Secure invocar (Consumer): un solo adaptador sirve para ambos niveles.
    private final Consumer<Secure> operation;

    public SecureAdapter(Secure secure, Consumer<Secure> operation){
        //-- Falla pronto si falta el Adaptee o la operación.
        this.secure = Objects.requireNonNull(secure);
        this.operation = Objects.requireNonNull(operation);
    }

    @Override
    public void pay() {
        // NOTESE!
        //-- Traducción: pay() se convierte en la operación elegida sobre el Adaptee (Secure::payWithSecureLevelZ o ...A).
        operation.accept(secure);
    }
}
