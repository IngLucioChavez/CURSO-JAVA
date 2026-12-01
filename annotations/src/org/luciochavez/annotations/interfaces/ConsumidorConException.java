package org.luciochavez.annotations.interfaces;

/*
 * Interfaz funcional similar a Consumer, pero su método declara
 * "throws E", así la lambda puede lanzar excepciones checked.
 * T: tipo del elemento. E: tipo de la excepción.
 */

@FunctionalInterface
public interface ConsumidorConException<T,E extends Exception> {

    void aceptar(T elemento) throws E;

}
