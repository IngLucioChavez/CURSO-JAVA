package org.lchavez.recursividad.models;

import java.util.ArrayList;
import java.util.List;
/*
 * Patrón Composite: un Componente puede contener otros Componentes (hijos),
 * y cada hijo puede tener sus propios hijos. Forma un árbol de profundidad variable.
 * Por eso es el caso ideal para recursividad: se procesa un nodo y se repite lo mismo con sus hijos.
 */
public class Componente {

    private String nombre;
    private List<Componente> hijos;
    //- nivel = profundidad del nodo en el árbol (la raíz es 0). Solo se usa para mostrar la indentación.
    // NOTESE! nivel NO se asigna al construir el objeto, lo asigna el método recursivo al recorrer el árbol.
    //-- Antes de recorrer, getNivel() devuelve 0 (valor por defecto del int).
    private int nivel;

    public Componente(String nombre) {
        this.nombre = nombre;
        this.hijos = new ArrayList<>();
    }

    public List<Componente> getHijos() {
        return hijos;
    }

    public void setHijos(List<Componente> hijos) {
        this.hijos = hijos;
    }

    public String getNombre() {
        return nombre;
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = nivel;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    //- addComponente retorna this para encadenar llamadas (fluent interface)
    //-> pc.addComponente(a).addComponente(b) agrega a y b al mismo padre (pc)
    public Componente addComponente(Componente componente){
        hijos.add(componente);
        return this;
    }

    //- evita repetir !hijos.isEmpty() en cada validación
    public boolean tieneHijos(){
        return !hijos.isEmpty();
    }

}
