package org.lchavez.patrones.behavior.command.commands;

import org.lchavez.patrones.behavior.command.core.Command;
import org.lchavez.patrones.behavior.command.core.CreditCard;
import org.lchavez.patrones.behavior.command.exceptions.EstatusTarjetaException;
//-- ConcreteCommand: desactivar la tarjeta. Precondición: debe estar activa.
// NOTESE! undo() solo reactiva el estado; no envía PIN ni SMS.
public class CreditCardDeactivateCommand implements Command {

    private final CreditCard creditCard;

    public CreditCardDeactivateCommand(CreditCard creditCard){
        if( creditCard == null )
            throw new IllegalArgumentException("asignación de creditCard nula");
        this.creditCard = creditCard;
    }

    @Override
    public void execute() throws EstatusTarjetaException{
        if( !creditCard.isActive() )
            throw new EstatusTarjetaException("tarjeta actualmente inactiva");

        creditCard.deactivate();
        creditCard.sendSmsToCustomerDeactivate();
    }

    @Override
    public void undo() {
        creditCard.activate();
    }
}
