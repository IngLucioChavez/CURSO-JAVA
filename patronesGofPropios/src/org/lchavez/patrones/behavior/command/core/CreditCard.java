package org.lchavez.patrones.behaviour.command.core;

public class CreditCard {

    public void sendPinNumberToCustomer(){
        System.out.println("el pin number ha sido enviado al cliente.");
    }
    public void sendSmsToCustomerActivate(){
        System.out.println("sms informando a cliente que tarjeta ha sido activada");
    }
    public void activate(){
        System.out.println("la tarjeta ha sido activada");
    }
    public void deactivate(){
        System.out.println("la tarjeta ha sido desactivada");
    }
    public void sendSmsToCustomerDesactivate(){
        System.out.println("el sms ha sido enviado al cliente que su tarjeta ha sido desactivada");
    }

}
