package org.lchavez.patrones.structural.decorator;

import org.lchavez.patrones.structural.decorator.core.NotificationSender;
import org.lchavez.patrones.structural.decorator.decorators.LoggingSender;
import org.lchavez.patrones.structural.decorator.decorators.SignatureSender;
import org.lchavez.patrones.structural.decorator.decorators.ValidationSender;
import org.lchavez.patrones.structural.decorator.sender.EmailSender;

public class EjemploDecorator {
    public static void main(String[] args) {

        System.out.println("----------------- sec1");
        //-- sec1: sin decoradores.
        NotificationSender email = new EmailSender();
        email.send("lucio","hola");
        System.out.println();

        System.out.println("----------------- sec2");
        // NOTESE!
        //-- La pila se lee de afuera hacia adentro: Logging( Validation( Signature( Email ) ) ).
        NotificationSender email2 = new LoggingSender(new ValidationSender(new SignatureSender(new EmailSender(),"Lucho fran")));
        email2.send("lucio","hellow");
        System.out.println();

        System.out.println("----------------- sec3");
        NotificationSender email3 = new LoggingSender(new ValidationSender(new SignatureSender(new EmailSender(),"Lucho fran")));
        try{
            //-> Mensaje vacío: Validation lanza la excepción; Signature y Email nunca se ejecutan.
            email3.send("lucio","");
        } catch ( IllegalArgumentException e){
            System.out.println(e.getMessage());
            //-- El stack trace muestra las capas apiladas: Validation, Decorator, Logging, main.
            for(StackTraceElement ee :e.getStackTrace()){
                System.out.println(ee.toString());
            }
        }
        System.out.println();

        System.out.println("----------------- sec4");
        // NOTESE!
        //-- Mismos decoradores en otro orden: Validation( Signature( Logging( Email ) ) ). El orden cambia lo que ve cada capa.
        NotificationSender email4 = new ValidationSender(new SignatureSender(new LoggingSender(new EmailSender()),"xXx"));
        email4.send("lucio","hello");
        System.out.println();


    }
}
