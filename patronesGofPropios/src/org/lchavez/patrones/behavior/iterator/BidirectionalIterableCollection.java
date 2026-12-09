package org.lchavez.patrones.behavior.iterator;

//-- Colección que además ofrece recorrido en ambos sentidos; extiende el contrato básico.
public interface BidirectionalIterableCollection<T> extends IterableCollection<T>{
    //-- Devuelve el tipo específico del iterador: el cliente no necesita cast.
    BidirectionalIterator<T> bidirectionalIterator();
}
