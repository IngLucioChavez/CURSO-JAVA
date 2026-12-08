package org.lchavez.patrones.behavior.observer;

import java.util.ArrayList;
import java.util.List;

//-- ConcreteSubject / intermediario genérico: lleva la lista de observadores y los avisa.
//-- private final: la lista no se reemplaza ni se expone.
//-- attach evita duplicados: adjuntar dos veces notificaría dos veces.
public class MessagePublisher<T> implements Subject<T>{

    private final List<Observer<T>> observers = new ArrayList<>();

    //- adjuntar
    @Override
    public void attach(Observer<T> o) {
        if( o == null)
            throw new IllegalArgumentException("observador nulo");
        if( !observers.contains(o) )
            observers.add(o);
    }

    //- separar
    @Override
    public void detach(Observer<T> o) {
        if( o == null)
            throw new IllegalArgumentException("observador nulo");
        observers.remove(o);
    }

    @Override
    public void notifyUpdate(T obj) {

        if( obj == null)
            throw new IllegalArgumentException("referencia a objeto de notificación nula");
        //- para fines didácticos y saber como se haría con stream
        //new ArrayList<>(observers).forEach(o -> o.update(obj));
        // NOTESE! se itera sobre una COPIA:
        //-- si un observador se desuscribe durante el aviso, no se produce ConcurrentModificationException.
        // NOTESE! cada observador se avisa dentro de su propio try/catch:
        //-- un fallo no impide que los demás reciban el aviso.
        //-- Se relanza el primer error al final; los demás quedan como suprimidos (getSuppressed()).
        //-- addSuppressed (Java 7+): adjunta una excepción a otra sin perderla.
        //-- Orden de aviso = orden de registro (el patrón no lo garantiza).
        //-- Riesgo: sin detach, retiene al observador (fuga de memoria).
        RuntimeException falla = null;
        for(Observer<T> o: new ArrayList<>(observers)){
            try{
                o.update(obj);
            } catch ( RuntimeException e ) {
                if( falla == null ) falla = e;
                else falla.addSuppressed(e);
            }
        }

        if( falla != null )
            throw falla;

    }
}
