package org.lchavez.patrones.behavior.iterator;

//-- Contrato ampliado: solo los iteradores que pueden retroceder lo implementan (Segregación de Interfaces I de SOLID).
public interface BidirectionalIterator<T> extends Iterator<T> {
    // NOTESE!
    //-- previous devuelve el elemento que acaba de cruzar el cursor (igual que java.util.ListIterator).
    boolean hasPrevious();
    T previous();
}
