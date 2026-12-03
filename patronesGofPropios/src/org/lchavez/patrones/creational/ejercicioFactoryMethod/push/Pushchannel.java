package org.lchavez.patrones.creational.ejercicioFactoryMethod.push;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.Message;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationChannel;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.NotificationFail;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.utilities.Utilities;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
//-- ConcreteProduct: sin public, solo su creador (mismo paquete) puede instanciarlo.
class Pushchannel implements NotificationChannel {

    private final Map<String,String> configuraciones;
    private final String TIPO = "Push";

    public Pushchannel(Map<String,String> configuraciones){
        this.configuraciones = configuraciones;
    }
    //-- Simulación: falla con 1 a 9 (90 %); solo envía con 10.
    @Override
    public void deliver(Message message) throws NotificationFail {

        int number = ThreadLocalRandom.current().nextInt(1,11);
        int[] numerosError = {1,2,3,4,5,6,7,8,9};

        if( Arrays.stream(numerosError).anyMatch(v->v == number) )
            throw new NotificationFail(String.format("Falló la notificación [%s] con id [%s]",TIPO,message.getId()));

        System.out.println("\nUtilizando configuraciones: ");
        System.out.println(Utilities.convertirMapAString(configuraciones));

        System.out.printf("%s envíado:\n\tid notifcación: %s\n\tmensaje: %s\n\tdestinatario: %s\n",
                TIPO,message.getId(),message.getTexto(),message.getDestinatario());

    }



}
