package org.lchavez.patrones.behavior.iterator;

//-- Aggregate: toda colección recorrible crea su propio iterador (Factory Method).
public interface IterableCollection<T> {
    Iterator<T> iterator();
}
