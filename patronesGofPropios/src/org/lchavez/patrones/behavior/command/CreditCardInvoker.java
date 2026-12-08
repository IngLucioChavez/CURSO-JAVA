package org.lchavez.patrones.behaviour.command;

import org.lchavez.patrones.behaviour.command.core.Command;

public class CreditCardInvoker {

    private Command command;

    public CreditCardInvoker(){
    }

    public void setCommand(Command command) {
        this.command = command;
    }

    public void run(){
        if( command == null )
            throw new IllegalStateException("no hay comando asignado");
        command.execute();
    }

}
