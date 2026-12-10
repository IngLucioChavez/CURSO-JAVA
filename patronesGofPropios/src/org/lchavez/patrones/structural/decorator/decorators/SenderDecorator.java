package org.lchavez.patrones.structural.decorator.decorators;

import org.lchavez.patrones.structural.decorator.core.NotificationSender;
import java.util.Objects;

//-- DECORATOR abstracto: ES un NotificationSender y TIENE un NotificationSender.
public abstract class SenderDecorator implements NotificationSender {

    // NOTESE!
    //-- Referencia al objeto envuelto (puede ser el base u otro decorador): por eso se apilan.
    protected final NotificationSender delegate;

    //-- protected: solo los decoradores concretos lo usan.
    protected SenderDecorator(NotificationSender delegate) {
        //-- Falla pronto si no hay objeto que envolver.
        Objects.requireNonNull(delegate,"objeto delegate nulo");
        this.delegate = delegate;
    }

    @Override
    public void send(String to, String message) {
        //-- Por defecto solo delega; cada decorador concreto añade su comportamiento.
        delegate.send(to,message);
    }
}
