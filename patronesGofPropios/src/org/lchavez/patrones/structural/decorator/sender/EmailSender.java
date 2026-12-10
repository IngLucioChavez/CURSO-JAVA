package org.lchavez.patrones.structural.decorator.sender;

import org.lchavez.patrones.structural.decorator.core.NotificationSender;

//-- ConcreteComponent: objeto base "desnudo", sin validación, firma ni log.
public class EmailSender implements NotificationSender {
    @Override
    public void send(String to, String message) {
        //-> Imprime: [Email] to: lucio - message: hola
        System.out.println(String.format("[Email] to: %s - message: %s",to,message));
    }
}
