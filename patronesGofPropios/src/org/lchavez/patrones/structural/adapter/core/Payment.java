package org.lchavez.patrones.structural.adapter.core;

//-- ADAPTER (Target): la interfaz que el cliente espera; no sabe nada de niveles de seguridad.
public interface Payment {
    //-> Realiza el pago.
    void pay();
}
