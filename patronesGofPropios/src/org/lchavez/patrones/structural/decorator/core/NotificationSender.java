package org.lchavez.patrones.structural.decorator.core;

//-- DECORATOR (Component): interfaz común. El cliente solo conoce esto, ya sea el objeto base o un decorador.
public interface NotificationSender {
    //-> Envía un mensaje al destinatario.
    void send(String to, String message);
}
