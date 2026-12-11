package org.lchavez.patrones.structural.proxy.core;

//-- PROXY (Subject): interfaz común. El cliente solo la conoce; no sabe si recibe el servicio real o un proxy.
public interface ReportService {
    //-> Devuelve el reporte solicitado.
    String generate(String reportId);
}
