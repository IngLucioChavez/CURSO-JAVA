package org.lchavez.patrones.structural.decorator.decorators;

import org.lchavez.patrones.structural.decorator.core.NotificationSender;
import java.util.Objects;

//-- ConcreteDecorator: valida ANTES de delegar. Si falla, la cadena se corta.
public class ValidationSender extends SenderDecorator{

    public ValidationSender(NotificationSender delegate) {
        super(delegate);
    }

    @Override
    public void send(String to, String message) {

        //-- Valida el mensaje original: por eso va por fuera del decorador de firma.
        Objects.requireNonNull(to,"destinatario nulo");
        Objects.requireNonNull(message,"mensaje nulo");
        if( to.trim().isEmpty() )
            throw new IllegalArgumentException("destinatario vacío");
        if( message.trim().isEmpty() )
            throw new IllegalArgumentException("mensaje vacío");

        // NOTESE!
        //-- Solo llega aquí si todo fue válido; EmailSender nunca se ejecuta si falla algo antes.
        super.send(to, message);
    }
}
