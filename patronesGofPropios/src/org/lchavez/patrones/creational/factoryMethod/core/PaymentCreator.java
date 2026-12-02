package org.lchavez.patrones.creational.factoryMethod.core;

import java.util.Objects;

public abstract class PaymentCreator {
    // NOTESE! Este es el Factory Method: no dice QUÉ pago crea, lo deciden las subclases.
    //-- protected: es un detalle interno; el cliente nunca lo llama directamente.
    protected abstract Payment createPayment();
    // NOTESE! Esta lógica es común a todos los pagos y NO cambia al agregar uno nuevo.
    //-- final: impide que una subclase la sobrescriba y rompa el flujo.
    public final void processPayment(){

        Payment pago = Objects.requireNonNull(createPayment(),"createPayment() no puede devolver null");
        System.out.println("Iniciando proceso de pago...");
        try {
            //- Thread.sleep simula la latencia de una pasarela de pago (en un caso real sería una llamada de red)
            Thread.sleep(1000);
            pago.doPayment();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Pago interrumpido...");
        }
        System.out.println("Finalizando proceso de pago...");

    }

}
