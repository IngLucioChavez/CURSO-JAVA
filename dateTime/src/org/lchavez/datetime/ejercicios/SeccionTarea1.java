package org.lchavez.datetime.ejercicios;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class SeccionTarea1 {

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        //- Se obtiene la fecha actual una sola vez
        LocalDate hoy = LocalDate.now();
        LocalDate nacimiento = leerFechaNacimiento(entrada, hoy);

        Period edad = Period.between(nacimiento, hoy);
        System.out.printf("tienes: %d años, %d meses y %d días%n",
                edad.getYears(), edad.getMonths(), edad.getDays());

        LocalDate proximo = proximoCumpleanios(nacimiento, hoy);
        if (proximo.isEqual(hoy)) {
            System.out.println("¡Feliz cumpleaños!");
        } else {
            Period falta = Period.between(hoy, proximo);
            System.out.printf("Faltan %d meses y %d días para tu cumpleaños%n",
                    falta.getMonths(), falta.getDays());
        }
    }

    //- Pide la fecha hasta que sea válida
    static LocalDate leerFechaNacimiento(Scanner entrada, LocalDate hoy) {
        while (true) {
            System.out.println("Ingresa tu fecha de nacimiento (AAAA-MM-DD)");
            String texto = entrada.nextLine().trim();
            try {
                LocalDate fecha = LocalDate.parse(texto);
                if (!fecha.isAfter(hoy)) { //- validar que la fecha no sea futura
                    return fecha;
                }
                System.out.println("La fecha no puede ser futura");
            } catch (DateTimeParseException e) {
                System.out.printf("Fecha inválida: [%s]%n", texto);
            }
        }
    }

    // NOTESE! los años se suman siempre a la fecha de nacimiento original
    //-- Así un 29 de febrero se conserva en los años bisiestos
    static LocalDate proximoCumpleanios(LocalDate nacimiento, LocalDate hoy) {
        int anios = hoy.getYear() - nacimiento.getYear();
        LocalDate cumple = nacimiento.plusYears(anios);
        return cumple.isBefore(hoy) ? nacimiento.plusYears(anios + 1) : cumple;
    }
}
