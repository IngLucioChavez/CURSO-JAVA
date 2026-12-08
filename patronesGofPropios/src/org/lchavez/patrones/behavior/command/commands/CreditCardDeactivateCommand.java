package org.lchavez.patrones.behaviour.command.commands;

import org.lchavez.patrones.behaviour.command.core.Command;
import org.lchavez.patrones.behaviour.command.core.CreditCard;

public class CreditCardDeactivateCommand implements Command {

    private final CreditCard creditCard;

    public CreditCardDeactivateCommand(CreditCard creditCard){
        this.creditCard = creditCard;
    }

    @Override
    public void execute() {
        creditCard.deactivate();
        creditCard.sendSmsToCustomerDesactivate();
    }
}
