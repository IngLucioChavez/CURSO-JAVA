package org.lchavez.patrones.creational.ejercicioFactoryMethod.whatsapp;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.Message;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationChannel;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.NotificationFail;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.utilities.Utilities;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

//-- ConcreteProduct: sin public, solo su creador (mismo paquete) puede instanciarlo.
class WhatsappChannel implements NotificationChannel {

    private final Map<String, Object> configuraciones;
    private final String TIPO = "Whastapp";

    public WhatsappChannel(Map<String,Object> configuraciones){
        this.configuraciones = configuraciones;
    }
    //-- Simulación: 1, 3 y 5 tardan 1 s; 2, 4 y 6 fallan; el resto envía de inmediato.
    public void deliver(Message message) throws NotificationFail {
        int number = ThreadLocalRandom.current().nextInt(1,11);
        int[] tiempo = {1,3,5};
        int[] fallo = {2,4,6};

        if( Arrays.stream(tiempo).anyMatch(v -> v == number) ){
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                //-- Se restaura la bandera de interrupción y se avisa con NotificationFail.
                Thread.currentThread().interrupt();
                throw new NotificationFail(String.format("Notificación [%s] con id [%s] interrumpida",TIPO,message.getId()));
            }
        } else if( Arrays.stream(fallo).anyMatch(v-> v == number) ){
            throw new NotificationFail(String.format("Fallo en la notificación [%s] con id [%s]",TIPO,message.getId()));
        }

        System.out.println("\nUtilizando configuraciones: ");
        System.out.println(Utilities.convertirMapAString(configuraciones));

        System.out.printf("%s envíado:\n\tid notifcación: %s\n\tmensaje: %s\n\tdestinatario: %s\n",
                TIPO,message.getId(),message.getTexto(),message.getDestinatario());


    }
}
