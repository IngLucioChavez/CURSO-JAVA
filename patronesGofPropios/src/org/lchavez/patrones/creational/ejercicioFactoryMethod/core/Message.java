package org.lchavez.patrones.creational.ejercicioFactoryMethod.core;

import java.util.concurrent.atomic.AtomicInteger;
//-- Inmutable (final, sin setters): un reintento reenvía el mismo mensaje con el mismo id.
public final class Message {

    private final int id;
    private final String texto;
    private final String destinatario;
    //-- AtomicInteger: getAndIncrement() es atómico y evita ids repetidos entre hilos.
    private static AtomicInteger nextId = new AtomicInteger(1);

    public Message(String destinatario, String mensaje) {
        this.destinatario = destinatario;
        this.texto = mensaje;
        this.id = nextId.getAndIncrement();
    }

    public String getDestinatario() {
        return destinatario;
    }

    public int getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

}
