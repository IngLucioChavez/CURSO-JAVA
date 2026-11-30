package org.lchavez.datetime.ejercicios;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class EjemploZoneDateTime2 {
    public static void main(String[] args) {

        /*
         * Ejercicio: vuelo de Francia a México con duración de 8 horas.
         * Se muestran la partida y la llegada en el horario de ambos países.
         */

        //- Convirtiendo el texto a fecha y hora con un formato personalizado
        // NOTESE! el patrón debe coincidir con el texto
        //-- Si los separadores no coinciden, lanza DateTimeParseException
        LocalDateTime fechaDeViaje = LocalDateTime.parse("2027/01/15 15:30:03",
                DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));

        //- Definiendo las zonas horarias y la duración del vuelo
        ZoneId zonaMexico = ZoneId.of("America/Mexico_City");
        ZoneId zonaFrancia = ZoneId.of("Europe/Paris");
        Duration duracionVuelo = Duration.ofHours(8);

        //- Asignando la zona de Francia a la fecha de viaje (no convierte la hora)
        ZonedDateTime fechaPartidaFrancia = ZonedDateTime.of(fechaDeViaje, zonaFrancia);

        //- Sumando la duración y convirtiendo la llegada al horario de México
        // NOTESE! plus() y withZoneSameInstant() hacen cosas distintas
        //-- plus() avanza en el tiempo
        //-- withZoneSameInstant() muestra el mismo momento en otra zona
        ZonedDateTime fechaLlegadaMexico = fechaPartidaFrancia
                .plus(duracionVuelo)
                .withZoneSameInstant(zonaMexico);

        System.out.println("==== Horario de Francia");
        System.out.println("fecha partida: " + fechaPartidaFrancia);
        //-> fecha partida: 2027-01-15T15:30:03+01:00[Europe/Paris]
        System.out.println("fecha llegada: " + fechaPartidaFrancia.plus(duracionVuelo));
        //-> fecha llegada: 2027-01-15T23:30:03+01:00[Europe/Paris]

        System.out.println("==== Horario de México");
        System.out.println("fecha partida: " + fechaPartidaFrancia.withZoneSameInstant(zonaMexico));
        //-> fecha partida: 2027-01-15T08:30:03-06:00[America/Mexico_City]
        System.out.println("fecha llegada: " + fechaLlegadaMexico);
        //-> fecha llegada: 2027-01-15T16:30:03-06:00[America/Mexico_City]

    }
}
