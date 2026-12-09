package org.lchavez.patrones.behavior.state;

public class EjemploState {
    public static void main(String[] args) {
        //-- El cliente nunca llama a setState: solo usa alert() y pressButton(); el cambio ocurre dentro.
        Mobile contexto = new Mobile();
        for(int i=0; i<4; i++){
            contexto.alert();
            contexto.pressButton();
        }
        //-> Salida: con sonido, en silencio, vibrando, con sonido.

    }
}
