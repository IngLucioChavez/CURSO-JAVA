package org.lchavez.patrones.structural.decorator.decorators;

import org.lchavez.patrones.structural.decorator.core.NotificationSender;

//-- ConcreteDecorator: actúa ANTES y DESPUÉS de delegar.
public class LoggingSender extends SenderDecorator{

    public LoggingSender(NotificationSender delegate) {
        super(delegate);
    }

    @Override
    public void send(String to, String message) {
        //-> Imprime: [LOG] - enviando a [lucio]
        System.out.println(String.format("[LOG] - enviando a [%s]",to));
        try{
            //-- Delega en el siguiente eslabón de la pila.
            super.send(to, message);
            //-> Solo se imprime si el envío no falló.
            System.out.println("[LOG] - envíado OK");
        // NOTESE!
        //-- Registra el fallo y vuelve a lanzar (throw e): un decorador no debe tragarse la excepción.
        } catch ( RuntimeException e ){
            System.out.println("[LOG] - envío FAIL");
            throw e;
        }
    }
}
