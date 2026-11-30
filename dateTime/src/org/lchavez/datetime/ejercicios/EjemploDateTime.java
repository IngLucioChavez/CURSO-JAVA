package org.lchavez.datetime.ejercicios;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;

public class EjemploDateTime {
    public static void main(String[] args) {

        //-obteniendo fecha actual
        LocalDate fechaActual = LocalDate.now();
        System.out.println(fechaActual); //-> 2026-11-30
        System.out.println(fechaActual.getDayOfMonth()); //-> 30
        System.out.println(fechaActual.getDayOfWeek()); //-> MONDAY
        System.out.println(fechaActual.getMonth()); //-> NOVEMBER
        System.out.println(fechaActual.getYear()); //-> 2026
        //-definiendo fecha
        fechaActual = LocalDate.of(2026,12,20);
        System.out.println(fechaActual); //-> 2026-12-20
        //- definiendo fecha con ENUM Month
        fechaActual = LocalDate.of(2026, Month.DECEMBER,25);
        System.out.println(fechaActual); //-> 2026-12-25
        //- definiendo fecha con parseo
        //- parse() siempre debe llevar formato yyyy-mm-dd
        fechaActual = LocalDate.parse("2026-12-12");
        System.out.println(fechaActual); //-> 2026-12-12
        //- sumando un día a la fecha actual
        LocalDate maniana = LocalDate.now().plusDays(1);
        System.out.println(maniana); //-> 2026-12-01
        //- retrocediendo un mes
        LocalDate oneMesAnterior = LocalDate.now().minus(1, ChronoUnit.MONTHS);
        System.out.println(oneMesAnterior); //-> 2026-10-30
        //- obteniendo día de la semana
        DayOfWeek diaSemana = LocalDate.parse("2026-01-12").getDayOfWeek();
        System.out.println(diaSemana); //-> MONDAY
        //- obteniendo día de mes
        int diaMes = LocalDate.parse("2026-10-03").getDayOfMonth();
        System.out.println(diaMes); //-> 3
        //- saber si el año es bisiesto
        boolean esBisiesto = LocalDate.now().isLeapYear();
        System.out.println(esBisiesto ? "si" : "no"); //-> no
        //- validar que una fecha sea anterior a otra
        boolean esAnterior = LocalDate.parse("2026-01-01").isBefore(LocalDate.parse("2026-02-01"));
        System.out.println(esAnterior ? "si" : "no"); //-> si
        //- validar que una fecha sea posterior a otra
        boolean esPosterior = LocalDate.parse("2026-01-01").isAfter(LocalDate.parse("2026-02-01"));
        System.out.println(esPosterior ? "si" : "no"); //-> no

    }
}
