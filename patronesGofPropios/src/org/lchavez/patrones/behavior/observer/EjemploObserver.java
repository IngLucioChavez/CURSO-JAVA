package org.lchavez.patrones.behavior.observer;

import java.util.concurrent.TimeUnit;

public class EjemploObserver {
    public static void main(String[] args) throws InterruptedException {

        //-- Client: crea el dato, los observadores y el publicador; registra y avisa.
        Coche coche = new Coche();
        Peaton peaton = new Peaton();
        Semaforo semaforo = new Semaforo(EstatusSemaforo.ROJO);
        MessagePublisher<Semaforo> messagePublisher = new MessagePublisher<>();

        messagePublisher.attach(coche);
        messagePublisher.attach(peaton);
        messagePublisher.notifyUpdate(semaforo);
        //-> semáforo rojo para coche -> COCHE NO puede pasar
        //-> semáforo verde para peatón -> PEATÓN SI puede pasar
        TimeUnit.SECONDS.sleep(2);
        //-- TimeUnit.SECONDS.sleep(2): pausa el hilo (wait() exige synchronized).
        // NOTESE! notifyUpdate se llama a mano después de cambiar el estado.
        semaforo.setEstatus(EstatusSemaforo.VERDE);
        messagePublisher.notifyUpdate(semaforo);
        //-> semáforo verde para coche -> COCHE SI puede pasar
        //-> semáforo rojo para peatón -> PEATÓN NO puede pasar
        //-- Si algún observador fallara, notifyUpdate lanzaría la primera excepción tras avisar a todos.

    }
}
