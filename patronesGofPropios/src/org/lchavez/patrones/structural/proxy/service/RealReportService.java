package org.lchavez.patrones.structural.proxy.service;

import org.lchavez.patrones.structural.proxy.core.ReportService;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

//-- REAL SUBJECT: hace el trabajo real. No sabe nada de permisos ni de carga perezosa.
public class RealReportService implements ReportService {

    // NOTESE!
    //-- Crearlo es costoso (conecta a la base de datos): por eso se crea de forma perezosa con el proxy virtual.
    public RealReportService() {
        //-> Imprime: conectado a la base de datos... [operación costosa]
        System.out.println("conectado a la base de datos... [operación costosa]");
    }

    @Override
    public String generate(String reportId) {

        //-> Imprime: generando reporte [FACTURAS]
        System.out.println(String.format(Locale.ROOT,"generando reporte [%s]",reportId));
        try {
            //-- Simula una operación lenta.
            TimeUnit.SECONDS.sleep(1);
        } catch ( InterruptedException e ){
            // NOTESE!
            //-- Restablece la bandera de interrupción antes de lanzar la excepción: no se pierde la señal.
            Thread.currentThread().interrupt();
            throw new IllegalStateException("operación interrumpida");
        }

        return String.format(Locale.ROOT,"reporte <%s>",reportId);
    }
}
