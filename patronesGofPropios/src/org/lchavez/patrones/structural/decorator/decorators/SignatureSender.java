package org.lchavez.patrones.structural.decorator.decorators;

import org.lchavez.patrones.structural.decorator.core.NotificationSender;
import java.util.Objects;

//-- ConcreteDecorator: MODIFICA los datos antes de delegar (añade la firma).
public class SignatureSender extends SenderDecorator{

    //-- final: la firma no cambia después de crear el decorador.
    private final String signature;

    public SignatureSender(NotificationSender delegate, String signature) {

        // NOTESE!
        //-- super(...) va primero (Java 8-21); las validaciones propias van después.
        super(delegate);
        //-- Falla pronto si la firma es nula o vacía.
        Objects.requireNonNull(signature,"firma nula");
        if( signature.trim().isEmpty() )
            throw new IllegalArgumentException("firma vacía ");

        this.signature = signature;

    }

    @Override
    public void send(String to, String message) {
        //-- Delega con el mensaje ya firmado: el siguiente decorador recibe la versión modificada.
        super.send(to, message + "\n----- " + signature + " -----");
    }
}
