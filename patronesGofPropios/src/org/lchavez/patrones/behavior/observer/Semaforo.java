package org.lchavez.patrones.behavior.observer;
//-- Dato observado: el estado que los observadores consultan (modelo PULL).
//-- No notifica por sí mismo: el cliente avisa mediante el MessagePublisher.
//-- Valida que el estatus no sea nulo.
public class Semaforo {

    private EstatusSemaforo estatus;

    public Semaforo(EstatusSemaforo estatus) {
        if( estatus == null )
            throw new IllegalArgumentException("estatus de semáforo nulo");
        this.estatus = estatus;
    }

    public EstatusSemaforo getEstatus() {
        return estatus;
    }

    public void setEstatus(EstatusSemaforo estatus) {
        if( estatus == null )
            throw new IllegalArgumentException("estatus de semáforo nulo");
        this.estatus = estatus;
    }
}
