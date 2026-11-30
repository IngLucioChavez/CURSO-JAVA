package org.lchavez.datetime.ejercicios;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class EjemploLocalTime {
    public static void main(String[] args) {
        //-definiendo tiempo a partir de un momento de ejecución
        LocalTime ahora = LocalTime.now();
        System.out.println(ahora);
        System.out.println(ahora.getHour());
        System.out.println(ahora.getMinute());
        System.out.println(ahora.getSecond());
        System.out.println(ahora.getNano());
        //-definiendo tiempo a partir de enteros
        LocalTime tiempo = LocalTime.of(18,30);
        System.out.println(tiempo);//->18:30
        //-definiendo tiempo a partir de un texto
        tiempo = LocalTime.parse("06:30");
        System.out.println(tiempo);//->06:30
        System.out.println(tiempo.plus(1, ChronoUnit.HOURS));//->07:30
        System.out.println(tiempo.plusHours(1));//->07:30

        System.out.println(tiempo.isBefore(LocalTime.now())); //->true

    }
}
