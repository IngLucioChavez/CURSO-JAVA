package org.lchavez.patrones.creational.prototype.core;

//-- Prototype: contrato de copia; sin Cloneable ni excepción comprobada.
public interface Prototype<T>{
    T copy();
}
