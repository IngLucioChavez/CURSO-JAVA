package org.lchavez.patrones.structural.adapter.legacy;

//-- Adaptee concreto: solo soporta el nivel A (seguridad alta).
public class BlackCreditCard implements Secure {
    @Override
    public void payWithSecureLevelA() {
        //-> Imprime: pagando con seguridad alta(A).
        System.out.println("pagando con seguridad alta(A)");
    }

    // NOTESE!
    //-- El nivel Z no aplica a esta tarjeta; por eso queda sin implementación.
    @Override
    public void payWithSecureLevelZ() {
        // no implementar
    }
}
