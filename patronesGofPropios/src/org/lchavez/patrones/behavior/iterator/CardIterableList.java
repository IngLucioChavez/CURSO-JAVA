package org.lchavez.patrones.behavior.iterator;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;

//-- Mismo patrón con el contrato estándar de Java (Iterable): habilita for-each.
public class CardIterableList implements Iterable<Card> {

    private final Card[] cards;

    public CardIterableList(Card[] cards) {
        //-- Falla pronto si el arreglo es nulo.
        Objects.requireNonNull(cards,"colección nula");
        //-- Copia defensiva.
        this.cards = Arrays.copyOf(cards,cards.length);
    }

    // NOTESE!
    //-- Aquí Iterator es java.util.Iterator (import explícito), no la interfaz propia del paquete.
    @Override
    public Iterator<Card> iterator() {
        //- el iterador no permite remove(): la lista es de tamaño fijo.
        return Arrays.asList(cards).iterator();
    }
}
