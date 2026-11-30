package org.lchavez.datetime.ejercicios;

import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class EjemploLocalDateTime {
    public static void main(String[] args) throws InterruptedException {
        //- generando fecha con tiempo a partir del momento actual
        LocalDateTime actual = LocalDateTime.now();
        System.out.println(actual); //-> 2026-11-30T11:11:05.137003
        //- generando fecha con tiempo a partir de valores en constructor
        LocalDateTime fecha = LocalDateTime.of(2026, Month.DECEMBER,1,12,12,0);
        System.out.println(fecha); //-> 2026-12-01T12:12
        //- generando fecha con tiempo a partir de un texto
        fecha = LocalDateTime.parse("2026-12-12T12:12:12");
        System.out.println(fecha); //-> 2026-12-12T12:12:12
        System.out.println(fecha.plus(1, ChronoUnit.DAYS)); //-> 2026-12-13T12:12:12
        System.out.println(fecha.plusHours(2).plusMinutes(5)); //-> 2026-12-12T14:17:12
        System.out.println(fecha.getMonth()); //-> DECEMBER
        System.out.println(fecha.getDayOfMonth()); //-> 12
        System.out.println(fecha.getDayOfYear()); //-> 346
        System.out.println(fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("es","MX")));
        //-> sábado

        System.out.println(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")));
        //-> 2026/11/30 11:20:24

    }
}
