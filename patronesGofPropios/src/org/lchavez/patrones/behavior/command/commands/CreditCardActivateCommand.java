package org.lchavez.patrones.behaviour.command.commands;

import org.lchavez.patrones.behaviour.command.core.Command;
import org.lchavez.patrones.behaviour.command.core.CreditCard;

public class CreditCardActivateCommand implements Command {

    private final CreditCard creditCard;

    public CreditCardActivateCommand(CreditCard creditCard){
        this.creditCard = creditCard;
    }

    @Override
    public void execute() {
        creditCard.sendPinNumberToCustomer();
        creditCard.activate();
        creditCard.sendSmsToCustomerActivate();
    }
}
