package org.lchavez.patrones.behavior.observer;
//-- Observer<T>: contrato de quien reacciona al aviso.
//-- Java 8: con un solo método es interfaz funcional (admite lambda).
// NOTESE! no confundir con java.util.Observer (obsoleto desde Java 9).
public interface Observer<T> {
    void update(T obj);
}
