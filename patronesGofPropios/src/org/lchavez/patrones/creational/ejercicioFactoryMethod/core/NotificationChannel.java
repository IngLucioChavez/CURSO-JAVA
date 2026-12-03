package org.lchavez.patrones.creational.ejercicioFactoryMethod.core;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.NotificationFail;
//-- Product: contrato común de los canales; el Creator solo conoce esta interfaz.
//-- Java 17+: sealed limita con una lista cerrada (permits) quién puede implementar la interfaz.
// NOTESE! Aquí no conviene: agregar un canal obligaría a editar esta interfaz (rompe la O) y
//-- los permitidos tendrían que estar en el mismo paquete.
//-- Se usa cuando el conjunto de tipos es cerrado y conocido (estados, resultados);
//-- Factory Method busca lo contrario: extender sin tocar.
public interface NotificationChannel {
    void deliver(Message mensaje) throws NotificationFail;
}
