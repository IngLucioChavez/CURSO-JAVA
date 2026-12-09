package org.lchavez.patrones.behavior.iterator;

//-- Elemento que se recorre; no sabe nada del Iterator.
public class Card {

    //-- final: la tarjeta es inmutable; nadie cambia su tipo mientras se recorre.
    private final String type;

    public Card(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return "Card{" +
                "type='" + type + '\'' +
                '}';
    }
}
