package org.lchavez.patrones.creational.ejercicioFactoryMethod.core;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.NotificationFail;
//-- Product: contrato común de los canales; el Creator solo conoce esta interfaz.
public interface NotificationChannel {
    void deliver(Message mensaje) throws NotificationFail;
}
