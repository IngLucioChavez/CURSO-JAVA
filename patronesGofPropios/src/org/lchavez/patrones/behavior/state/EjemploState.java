package org.lchavez.patrones.behavior.state;

public class EjemploState {
    public static void main(String[] args) {

        Mobile contexto = new Mobile();
        for(int i=0; i<4; i++){
            contexto.alert();
            contexto.pressButton();
        }

    }
}
