package org.lchavez.patrones.creational.prototype.visa;

import org.lchavez.patrones.creational.prototype.core.Card;

import java.util.List;
//-- ConcretePrototype: sabe copiarse a sí mismo.
public class Visa extends Card {

    public Visa(String name, List<String> benefits) {
        super(name, benefits);
    }
    // NOTESE! el parámetro es Visa (Amex en la otra), no Card:
    //-- evita crear una Visa a partir de una Amex.
    public Visa(Visa otro) {
        super(otro);
    }

    @Override
    public void getCard() {
        System.out.println("tarjeta VISA");
        System.out.println("name = " + getName());
        System.out.println("benefits = " + getBenefits());
    }
    // NOTESE! retorno covariante: devuelve Visa (Amex en la otra), no Card.
    //-- el cliente que tiene el tipo concreto no necesita cast.
    @Override
    public Visa copy() {
        return new Visa(this);
    }
}
