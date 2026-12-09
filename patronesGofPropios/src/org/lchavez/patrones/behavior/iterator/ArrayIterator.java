package org.lchavez.patrones.behavior.iterator;

import java.util.NoSuchElementException;
import java.util.Objects;

//-- Iterador genérico y bidireccional: recorre cualquier arreglo; no sabe nada de Card.
public class ArrayIterator<T> implements BidirectionalIterator<T> {

    private final T[] objs;
    // NOTESE!
    //-- La posición vive en el iterador, no en la colección: permite varios recorridos independientes.
    private int position;

    public ArrayIterator(T[] objs){
        //-- Falla pronto si el arreglo es nulo.
        Objects.requireNonNull(objs, "colección nula");
        //-- No copia el arreglo: la copia defensiva la hace la colección (CardList), dueña de los datos.
        this.objs = objs;
        position = 0;
    }

    @Override
    public boolean hasNext() {
        return position < objs.length;
    }

    @Override
    public T next() {
        //-- Falla pronto con NoSuchElementException si ya no hay elementos.
        // NOTESE!
        //-- position++ devuelve el elemento y DESPUÉS avanza.
        if( !hasNext() )
            throw new NoSuchElementException("no existe elemento siguiente");
        return objs[position++];
    }

    @Override
    public boolean hasPrevious() {
        return position > 0;
    }

    @Override
    public T previous() {
        //-- Misma validación hacia atrás.
        // NOTESE!
        //-- --position primero retrocede y DESPUÉS devuelve (lo contrario a next).
        if( !hasPrevious() )
            throw new NoSuchElementException("no existe elemento anterior");
        return objs[--position];
    }
}
