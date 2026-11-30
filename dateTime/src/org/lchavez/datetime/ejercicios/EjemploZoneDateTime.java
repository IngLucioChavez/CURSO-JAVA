package org.lchavez.datetime.ejercicios;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class EjemploZoneDateTime {
    public static void main(String[] args) {

        /*
         * ZonedDateTime (Java 8+): fecha y hora con zona horaria. Es inmutable.
         * ZoneId identifica la zona con el formato "Región/Ciudad" y aplica
         * sus reglas, como el horario de verano.
         */

        //- Definiendo las zonas de origen y destino
        ZoneId zonaMexico = ZoneId.of("America/Mexico_City");
        ZoneId zonaMadrid = ZoneId.of("Europe/Madrid");

        //- Obteniendo la fecha y hora actual de México como hora de partida
        // NOTESE! se indica la zona al llamar a now()
        //-- LocalDateTime.now() toma la hora del equipo; asignarle después la zona
        //-- de México da un resultado erróneo si el equipo está en otra zona
        ZonedDateTime salidaMexico = ZonedDateTime.now(zonaMexico);

        //- Calculando la llegada, expresada en hora de Madrid
        // NOTESE! withZoneSameInstant() cambia la zona sin cambiar el instante
        //-- Convierte la hora del reloj; withZoneSameLocal() conserva la hora
        //-- del reloj y por lo tanto representa otro instante
        Duration duracionVuelo = Duration.ofHours(4);   // valor del ejercicio
        ZonedDateTime llegadaMadrid = salidaMexico
                .plus(duracionVuelo)
                .withZoneSameInstant(zonaMadrid);

        //- Mostrando los resultados con un formato legible
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        System.out.println("Salida de México: " + salidaMexico.format(formato));
        //-> Salida de México: 30-11-2026 11:43
        System.out.println("Llegada a Madrid: " + llegadaMadrid.format(formato));
        //-> Llegada a Madrid: 30-11-2026 22:43

    }
}
