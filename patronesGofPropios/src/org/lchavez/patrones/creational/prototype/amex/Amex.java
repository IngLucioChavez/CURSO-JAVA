package org.lchavez.patrones.creational.prototype.amex;

import org.lchavez.patrones.creational.prototype.core.Card;

import java.util.List;

public class Amex extends Card {
    public Amex(String name, List<String> benefits) {
        super(name, benefits);
    }

    public Amex(Amex otro){
        super(otro);
    }

    @Override
    public void getCard() {
        System.out.println("tarjeta AMEX");
        System.out.println("name = " + getName());
        System.out.println("benefits = " + getBenefits());
    }

    @Override
    public Amex copy() {
        return new Amex(this);
    }
}
