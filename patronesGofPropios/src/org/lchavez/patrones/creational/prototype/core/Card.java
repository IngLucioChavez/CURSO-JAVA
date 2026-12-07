package org.lchavez.patrones.creational.prototype.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
//-- Prototype abstracto: datos comunes y constructor de copia.
public abstract class Card implements Prototype<Card>{

    private String name;
    private List<String> benefits;

    public Card(String name, List<String> benefits){
        this.name = name;
        this.benefits = new ArrayList<>(benefits); //- copia defensiva
    }
    //-- protected: solo las subclases lo usan para copiarse.
    // NOTESE! this(otro.name, otro.benefits) pasa por el otro constructor:
    //-- así la copia defensiva de benefits se hace en un solo lugar.
    protected Card(Card otro){ //- constructor de copia
        this(otro.name,otro.benefits);
    }
    //-- Cada ConcretePrototype define cómo se describe.
    public abstract void getCard();

    public List<String> getBenefits() {
        // NOTESE! devolver la lista interna permitiría modificarla desde fuera:
        //-- c.getBenefits().add("fuga") alteraría la tarjeta sin pasar por addBenefit.
        //-- por eso se devuelve una vista inmodificable.
        //return benefits;
        return Collections.unmodifiableList(benefits);
    }
    //-- Devuelve this para encadenar: c.addBenefit("a").addBenefit("b").
    public Card addBenefit(String benefit){
        benefits.add(benefit);
        return this;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
