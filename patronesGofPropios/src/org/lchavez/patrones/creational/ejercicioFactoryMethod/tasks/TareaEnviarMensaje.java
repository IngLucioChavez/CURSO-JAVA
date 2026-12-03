package org.lchavez.patrones.creational.ejercicioFactoryMethod.tasks;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.Message;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationService;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.NotificationFail;
import java.util.concurrent.CountDownLatch;

public class TareaEnviarMensaje implements Runnable{

    private final NotificationService servicio;
    private final Message mensaje;
    private final CountDownLatch salida;   //-- barrera: los hilos esperan aquí hasta que el main la abra

    public TareaEnviarMensaje(NotificationService servicio, Message mensaje, CountDownLatch salida){
        this.servicio = servicio;
        this.mensaje = mensaje;
        this.salida = salida;
    }

    @Override
    public void run() {
        try {
            salida.await(); //- los dos hilos se bloquean hasta countDown()
            servicio.notificar(mensaje);
        } catch (NotificationFail e) {
            System.out.println(e.getMessage());
        } catch (InterruptedException e){
            Thread.currentThread().interrupt(); //-- se restaura la bandera, igual que en los canales
        }
    }
}
