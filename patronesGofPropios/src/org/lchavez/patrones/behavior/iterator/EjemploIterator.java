package org.lchavez.patrones.behavior.iterator;

public class EjemploIterator {
    public static void main(String[] args) {

        Card[] tarjetas = {
                new Card("visa"),
                new Card("master card"),
                new Card("amex"),
                new Card("google card"),
                new Card("apple card"),
        };

        //-- El cliente depende de la interfaz, no de CardList.
        BidirectionalIterableCollection<Card> lista = new CardList(tarjetas);
        //-- Pide el iterador bidireccional: sin cast y sin saber que hay un arreglo detrás.
        BidirectionalIterator<Card> iterator = lista.bidirectionalIterator();

        while(iterator.hasNext()){
            System.out.println(iterator.next());
        }
        //-> Imprime visa, master card, amex, google card, apple card.
        System.out.println("----reversa");
        while (iterator.hasPrevious()){
            System.out.println(iterator.previous());
        }
        //-> El cursor quedó al final: recorre en sentido inverso, de apple card a visa.

        System.out.println("\n\n============== interfaz java.util.iterable");

        //- donde CardIterableList implementa la interface Iterable de java.util
        CardIterableList lista2 = new CardIterableList(tarjetas);
        //-- for-each funciona porque la clase implementa Iterable; por dentro usa hasNext/next.
        for (Card card : lista2) { 
            System.out.println(card);
        }

    }
}
