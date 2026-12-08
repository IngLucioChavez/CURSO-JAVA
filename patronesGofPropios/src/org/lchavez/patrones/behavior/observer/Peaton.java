package org.lchavez.patrones.behavior.observer;
//-- ConcreteObserver: reacciona al estado del semáforo para peatones.
//-- Su lógica es la inversa a la de Coche: rojo para el coche = verde para el peatón.
public class Peaton implements Observer<Semaforo>{

    @Override
    public void update(Semaforo semaforo) {
        if( semaforo == null )
            throw new IllegalArgumentException("referencia a semáforo nula");

        if(semaforo.getEstatus() == EstatusSemaforo.ROJO){
            System.out.println("semáforo verde para peatón -> PEATÓN SI puede pasar");
        } else {
            System.out.println("semáforo rojo para peatón -> PEATÓN NO puede pasar");
        }

    }
}
