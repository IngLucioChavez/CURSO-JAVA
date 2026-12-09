package org.lchavez.patrones.behavior.iterator;

//-- Contrato de recorrido: separa "cómo recorrer" de "cómo se guarda la colección".
public interface Iterator<T> {
    boolean hasNext(); //-> true si quedan elementos hacia adelante.
    T next(); //-> Entrega el elemento actual y avanza la posición.
}
