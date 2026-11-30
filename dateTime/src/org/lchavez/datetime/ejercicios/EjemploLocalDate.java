package org.lchavez.datetime.ejercicios;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class EjemploLocalDate {
    public static void main(String[] args) {

        /*
         * LocalDate: fecha sin hora ni zona horaria. Es inmutable.
         * LocalTime (Java 8+): hora sin fecha ni zona horaria. Es inmutable.
         * Antes de Java 8 se usaban Date, Calendar o la librería Joda-Time.
         */

        //- Obteniendo la fecha actual
        // NOTESE! las salidas basadas en now() cambian según el día de ejecución
        //-- Los valores mostrados corresponden al 2026-11-30
        LocalDate fechaActual = LocalDate.now();
        System.out.println(fechaActual); //-> 2026-11-30
        System.out.println(fechaActual.getDayOfMonth()); //-> 30
        System.out.println(fechaActual.getDayOfWeek()); //-> MONDAY
        System.out.println(fechaActual.getMonth()); //-> NOVEMBER
        System.out.println(fechaActual.getMonth().getValue()); //-> 11
        System.out.println(fechaActual.getMonth().getDisplayName(TextStyle.FULL, Locale.of("es","MEX"))); //-> noviembre
        System.out.println(fechaActual.getYear()); //-> 2026
        //-definiendo fecha
        fechaActual = LocalDate.of(2026,12,20);
        System.out.println(fechaActual); //-> 2026-12-20
        //- definiendo fecha con ENUM Month
        fechaActual = LocalDate.of(2026, Month.DECEMBER,25);
        System.out.println(fechaActual); //-> 2026-12-25
        //- Definiendo una fecha a partir de un texto
        // NOTESE! parse(texto) espera el formato ISO yyyy-MM-dd
        //-- Con otro formato lanza DateTimeParseException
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
        System.out.println(diaSemana.getDisplayName(TextStyle.FULL,Locale.of("es","MX"))); //-> Lunes
        //- obteniendo día de mes
        int diaMes = LocalDate.parse("2026-10-03").getDayOfMonth();
        System.out.println(diaMes); //-> 3
        //- saber si el año es bisiesto
        boolean esBisiesto = LocalDate.now().isLeapYear();
        System.out.println(esBisiesto ? "si" : "no"); //-> no
        //- Comparando fechas
        // NOTESE! isBefore() e isAfter() son estrictos
        //-- Con fechas iguales ambos devuelven false; para eso existe isEqual()
        boolean esAnterior = LocalDate.parse("2026-01-01").isBefore(LocalDate.parse("2026-02-01"));
        System.out.println(esAnterior ? "si" : "no"); //-> si
        //- validar que una fecha sea posterior a otra
        boolean esPosterior = LocalDate.parse("2026-01-01").isAfter(LocalDate.parse("2026-02-01"));
        System.out.println(esPosterior ? "si" : "no"); //-> no

    }
}
