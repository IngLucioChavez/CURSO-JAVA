package org.lchavez.datetime.ejercicios;

import java.time.Duration;
import java.time.LocalDateTime;

public class EjemploDuration {
    public static void main(String[] args) {

        LocalDateTime t1 = LocalDateTime.now();
        LocalDateTime t2 = LocalDateTime.now().plusHours(23).plusMinutes(60).plusDays(3);

        Duration lapsus = Duration.between(t1,t2);

        System.out.println("lapsus = " + lapsus);
        //-> lapsus = PT74H17M0.000022S
        System.out.println("Cuántos segundos han pasado? = " + lapsus.toSeconds());
        System.out.println("Cuántos segundos han pasado? = " + lapsus.getSeconds());
        System.out.println("cuántos días han pasado? = " + lapsus.toDays());
        System.out.println("cuántas horas han pasado? = " + lapsus.toHours());
        //- sumando horas al tiempo transcurrido entre los dos momentos
        System.out.println("lapsus.plusHours(4) = " + lapsus.plusHours(4));

    }
}
