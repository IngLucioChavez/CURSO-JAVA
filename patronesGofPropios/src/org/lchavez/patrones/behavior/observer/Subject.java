package org.lchavez.patrones.behavior.observer;
//-- Subject<T>: contrato para registrar (attach), retirar (detach) y avisar (notifyUpdate).
//-- Genérico: sirve para cualquier tipo de mensaje.
public interface Subject<T> {
    void attach(Observer<T> o);
    void detach(Observer<T> o);
    void notifyUpdate(T obj);
}
