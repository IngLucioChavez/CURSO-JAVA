package org.lchavez.patrones.behavior.command;

import org.lchavez.patrones.behavior.command.commands.CreditCardActivateCommand;
import org.lchavez.patrones.behavior.command.commands.CreditCardDeactivateCommand;
import org.lchavez.patrones.behavior.command.commands.MacroCommand;
import org.lchavez.patrones.behavior.command.core.Command;
import org.lchavez.patrones.behavior.command.core.CreditCard;
import org.lchavez.patrones.behavior.command.exceptions.EstatusTarjetaException;
import java.util.ArrayList;
import java.util.List;

public class EjemploCommand {
    public static void main(String[] args) {

        //-- Client: crea el receptor, crea el comando con él y lo asigna al invocador.
        //-- El mismo invoker ejecuta acciones distintas solo cambiando el comando.
        //-> run: PIN, activada, SMS
        //-> undo: desactivada (sin SMS)
        //-> redo: PIN, activada, SMS (los efectos externos se repiten)

        CreditCard creditCard = new CreditCard();
        CreditCardInvoker invoker = new CreditCardInvoker();

        try{
            invoker.setCommand(new CreditCardActivateCommand(creditCard));
            System.out.println("-- run");
            invoker.run(); //- ejecuta comando para ACTIVAR y guarda en historial
            System.out.println("-- undo -- deshacer");
            //- revierte estado de tarjeta o sea a DESACTIVADA, no envía sms sólo cambia el estado de la tarjeta
            //- ejecutando el comando en el historial y lo pasa a rehacer
            invoker.undo();
            System.out.println("-- redo -- rehacer");
            invoker.redo(); //- reejecuta el comando guardado en rehacer y lo pasa a historial

            invoker.setCommand(new CreditCardDeactivateCommand(creditCard));
            System.out.println("-- run");
            invoker.run();
            System.out.println("-- undo -- deshacer");
            invoker.undo();
            System.out.println("-- redo -- rehacer");
            invoker.redo();
        } catch ( EstatusTarjetaException e){
            System.out.println("error de estado: " + e.getMessage());
        }

        //-- Macro: tarjeta nueva, porque el macro supone que empieza INACTIVA.
        // NOTESE! el macro pasa por el invocador: se maneja como un único comando en el historial.
        //-> macro undo: activada, desactivada (orden inverso, sin PIN ni SMS)
        System.out.println("\n======================== macro\n");

        CreditCard creditCard2 = new CreditCard();
        List<Command> comandos = new ArrayList<>();
        comandos.add(new CreditCardActivateCommand(creditCard2));
        comandos.add(new CreditCardDeactivateCommand(creditCard2));

        MacroCommand macro = new MacroCommand(comandos);
        try {
            invoker.setCommand(macro);
            invoker.run();
            invoker.undo();
            invoker.redo();
        } catch (EstatusTarjetaException e) {
            System.out.println("error de estado: " + e.getMessage());
        }

    }
}
