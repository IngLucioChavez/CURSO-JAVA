package org.lchavez.patrones.creational.prototype;

import org.lchavez.patrones.creational.prototype.core.Card;
import org.lchavez.patrones.creational.prototype.registry.CardRegistry;

public class EjemploPrototype {
    public static void main(String[] args) {

        Card c1 = CardRegistry.get("amex");
        Card c2 = CardRegistry.get("amex");

        System.out.println(c1 == c2);
        //-> false   (distintas instancias, aunque vengan de la misma plantilla)
        //-- Cada copia evoluciona por separado.
        c1.addBenefit("b1").addBenefit("b2").addBenefit("b5");
        c1.setName("per1");
        c1.getCard();
        //-> tarjeta AMEX
        //-> name = per1
        //-> benefits = [b1, b2, b5]
        System.out.println("-----");
        c2.setName("per2");
        c2.addBenefit("b3").addBenefit("b4");
        c2.getCard();
        //-> tarjeta AMEX
        //-> name = per2
        //-> benefits = [b3, b4]

    }
}
