package org.lchavez.datetime.ejercicios;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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

        //DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm:ss"); //- HH para formato 24hrs
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("hh:mm:ss a"); //- hh para formato 12hrs donde a puede ser am/pm
        System.out.println(formato.format(LocalTime.parse("18:30:52.123"))); //-> 06:30:52 p. m.
        System.out.println(formato.format(LocalTime.parse("06:30:52.123"))); //-> 06:30:52 a. m.
        System.out.println(LocalTime.MAX); //-> 23:59:59.999999999
        System.out.println(LocalTime.MIN); //-> 00:00

    }
}
