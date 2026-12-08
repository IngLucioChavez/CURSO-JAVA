package org.lchavez.patrones.behavior.command.commands;

import org.lchavez.patrones.behavior.command.core.Command;
import org.lchavez.patrones.behavior.command.core.CreditCard;
import org.lchavez.patrones.behavior.command.exceptions.EstatusTarjetaException;
//-- ConcreteCommand: activar la tarjeta.
// NOTESE! precondición: si ya está activa, lanza EstatusTarjetaException
//-- y el invocador no lo guarda en el historial.
//-- Un comando agrupa varios pasos del receptor: PIN -> activar -> SMS.
// NOTESE! undo() revierte solo el estado; no repite PIN ni SMS (efectos externos).
//-- redo() sí repite PIN y SMS, porque vuelve a llamar a execute().
public class CreditCardActivateCommand implements Command {

    private final CreditCard creditCard;

    public CreditCardActivateCommand(CreditCard creditCard){
        if( creditCard == null )
            throw new IllegalArgumentException("asignación de creditCard nula");
        this.creditCard = creditCard;
    }

    @Override
    public void execute() throws EstatusTarjetaException{

        if( creditCard.isActive() )
            throw new EstatusTarjetaException("tarjeta actualmente activa");

        creditCard.sendPinNumberToCustomer();
        creditCard.activate();
        creditCard.sendSmsToCustomerActivate();
    }

    @Override
    public void undo() {
        creditCard.deactivate();
    }
}
