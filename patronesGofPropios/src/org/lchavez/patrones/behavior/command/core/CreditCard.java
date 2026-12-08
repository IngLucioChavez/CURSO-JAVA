package org.lchavez.patrones.behavior.command.core;
//-- Receiver: realiza el trabajo real y guarda el estado (active) que los comandos consultan.
//-- Los envíos de PIN y SMS son efectos externos: no se pueden deshacer.
public class CreditCard {

    private boolean active;

    public boolean isActive(){
        return active;
    }

    public void sendPinNumberToCustomer(){
        System.out.println("el pin number ha sido enviado al cliente.");
    }
    public void sendSmsToCustomerActivate(){
        System.out.println("sms informando a cliente que tarjeta ha sido activada");
    }
    public void activate(){
        active = true;
        System.out.println("la tarjeta ha sido activada");
    }
    public void deactivate(){
        active = false;
        System.out.println("la tarjeta ha sido desactivada");
    }
    public void sendSmsToCustomerDeactivate(){
        System.out.println("el sms ha sido enviado al cliente que su tarjeta ha sido desactivada");
    }

}
