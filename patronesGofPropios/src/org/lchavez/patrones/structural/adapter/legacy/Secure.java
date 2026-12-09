package org.lchavez.patrones.structural.adapter.legacy;

//-- ADAPTER (Adaptee): interfaz existente e incompatible con Payment (código externo que no se modifica).
public interface Secure {
    // NOTESE!
    //-- Dos métodos distintos según el nivel de seguridad: el cliente no puede usarlos como Payment.
    void payWithSecureLevelA();
    void payWithSecureLevelZ();
}
