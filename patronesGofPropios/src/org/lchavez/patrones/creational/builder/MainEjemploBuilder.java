package org.lchavez.patrones.creational.builder;

public class MainEjemploBuilder {
    public static void main(String[] args) {
        //-- Obligatorios en el constructor del builder; opcionales encadenados en cualquier orden.
        Card tarjeta = new Card.CardBuilder("VISA","0000 0000 0000 1234")
                .credit(true)
                .expires(1020)
                .name("Lucio Chávez")
                .build();

        System.out.println(tarjeta);
        //-> CARD [hash: <varía>] type: VISA, number: ..., name: Lucio Chávez, expires: 1020, credit: true

        //-- Sin opcionales: se usan los valores por defecto (expires = 0, credit = false).
        Card tarjeta2 = new Card.CardBuilder("AMEX","0000 0000 0000 1234")
                .name("Lucio Chávez")
                .build();

        System.out.println(tarjeta2);
        //-> CARD [hash: <varía>] type: AMEX, number: ..., name: Lucio Chávez, credit: false

    }
}
