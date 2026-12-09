package org.lchavez.patrones.structural.adapter.legacy;

//-- Adaptee concreto: solo soporta el nivel Z (seguridad baja).
public class GoldCreditCard implements Secure {
    // NOTESE!
    //-- El nivel A no aplica a esta tarjeta; por eso queda sin implementación.
    @Override
    public void payWithSecureLevelA() {
        //no implementación
    }

    @Override
    public void payWithSecureLevelZ() {
        //-> Imprime: pagando con seguridad baja(Z).
        System.out.println("pagando con seguridad baja(Z)");
    }
}
