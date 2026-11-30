package org.lchavez.datetime.ejercicios;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;

public class EjemploPeriod {
    public static void main(String[] args) {
        /*
         * Period (Java 8+): cantidad de tiempo expresada en años, meses y días.
         * Es inmutable. Para horas, minutos y segundos se usa Duration.
         */

        //-- Period.between() recibe dos LocalDate, que no incluyen hora
        LocalDate fechaInicio = LocalDate.of(1993, 10, 3);
        LocalDate hoy = LocalDate.now();                      //-> 2026-11-30

        //- Creando una nueva fecha a partir de hoy, cambiando el día del mes
        // NOTESE! LocalDate es inmutable
        //-- withDayOfMonth() no modifica "hoy", devuelve una nueva instancia
        LocalDate fechaFin = hoy.withDayOfMonth(12);          //-> 2026-11-12

        //- Calculando el periodo entre ambas fechas
        Period periodo = Period.between(fechaInicio, fechaFin);

        System.out.println("periodo = " + periodo);           //-> periodo = P33Y1M9D
        //-- P = periodo, Y = años, M = meses, D = días
        System.out.println("años: " + periodo.getYears());    //-> años: 33
        System.out.println("meses: " + periodo.getMonths());  //-> meses: 1
        System.out.println("días: " + periodo.getDays());     //-> días: 9

        //- ¿Cuántos días han pasado en total?
        // NOTESE! getDays() no devuelve el total de días
        //-- Solo devuelve los días que sobran después de contar años y meses
        long totalDias = ChronoUnit.DAYS.between(fechaInicio, fechaFin);
        System.out.println("total de días: " + totalDias);    //-> total de días: 12093

    }
}
