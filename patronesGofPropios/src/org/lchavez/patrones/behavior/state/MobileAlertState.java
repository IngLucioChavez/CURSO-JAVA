package org.lchavez.patrones.behavior.state;
//-- Contrato del estado: cada estado define cómo reacciona a los eventos del contexto (Mobile).
public interface MobileAlertState {
    void alert(Mobile context);
    //-- El estado recibe el contexto para poder cambiarlo: así las transiciones viven en el estado.
    void pressButton(Mobile context);
}
