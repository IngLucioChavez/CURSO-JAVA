package org.lchavez.patrones.behavior.iterator;

import java.util.Arrays;
import java.util.Objects;

//-- Colección concreta: decide qué iterador entrega; el cliente no lo conoce.
public class CardList implements BidirectionalIterableCollection<Card> {

    private final Card[] cards;

    public CardList(Card[] cards) {
        Objects.requireNonNull(cards,"colección nula");
        //-- Copia defensiva: el cliente no puede alterar la colección cambiando su arreglo.
        this.cards = Arrays.copyOf(cards,cards.length);
    }

    @Override
    public Iterator<Card> iterator() {
        //-- Delega: un BidirectionalIterator también es un Iterator.
        return bidirectionalIterator();
    }

    @Override
    public BidirectionalIterator<Card> bidirectionalIterator() {
        //-- Cada llamada crea un iterador nuevo que empieza en la posición 0.
        return new ArrayIterator<>(cards);
    }
}
