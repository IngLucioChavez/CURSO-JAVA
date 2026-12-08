package org.lchavez.patrones.behaviour.command;

import org.lchavez.patrones.behaviour.command.commands.CreditCardActivateCommand;
import org.lchavez.patrones.behaviour.command.commands.CreditCardDeactivateCommand;
import org.lchavez.patrones.behaviour.command.core.CreditCard;

public class EjemploCommand {
    public static void main(String[] args) {

        CreditCard creditCard = new CreditCard();
        CreditCard creditCard2 = new CreditCard();
        CreditCardInvoker invoker = new CreditCardInvoker();

        invoker.setCommand(new CreditCardActivateCommand(creditCard));
        invoker.run();
        System.out.println("---------------------------");
        invoker.setCommand(new CreditCardDeactivateCommand(creditCard2));
        invoker.run();

    }
}
