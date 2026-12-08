package org.lchavez.patrones.behavior.observer;
//-- ConcreteObserver: reacciona al estado del semáforo para coches.
//-- Pull: consulta semaforo.getEstatus().
//-- Compara con == (enum). Si aparece un estado nuevo, el else lo trataría como "verde": conviene un switch.
public class Coche implements Observer<Semaforo>{
    @Override
    public void update(Semaforo semaforo) {

        if( semaforo == null )
            throw new IllegalArgumentException("referencia a semáforo nula");

        if(semaforo.getEstatus() == EstatusSemaforo.ROJO){
            System.out.println("semáforo rojo para coche -> COCHE NO puede pasar");
        } else {
            System.out.println("semáforo verde para coche -> COCHE SI puede pasar");
        }
    }
}
