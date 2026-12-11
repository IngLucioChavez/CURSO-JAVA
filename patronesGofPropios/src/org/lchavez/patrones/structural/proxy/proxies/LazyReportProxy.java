package org.lchavez.patrones.structural.proxy.proxies;

import org.lchavez.patrones.structural.proxy.core.ReportService;
import java.util.Objects;
import java.util.function.Supplier;

//-- PROXY VIRTUAL: crea el servicio real solo la primera vez que se usa (carga perezosa).
public class LazyReportProxy implements ReportService {

    //-- Cómo crear el servicio real; no se ejecuta hasta que haga falta.
    private final Supplier<ReportService> reportOperation;
    //-- Empieza en null: el real todavía no existe.
    private ReportService service;

    //-- Falla pronto si falta la forma de crear el servicio.
    public LazyReportProxy(Supplier<ReportService> reportOperation){
        Objects.requireNonNull(reportOperation,"operación del reporte nula");
        this.reportOperation = reportOperation;
    }

    @Override
    // NOTESE!
    //-- synchronized: con varios hilos, solo uno crea el servicio real (evita crear dos).
    public synchronized String generate(String reportId) {

        //-- Primera llamada: crea el real. Las siguientes reutilizan el mismo (no vuelve a conectar).
        if( service == null ) {
            service = reportOperation.get();
            if( service == null )
                throw new IllegalArgumentException("servicio en nulo");
        }

        //-- Delega en el servicio real.
        return service.generate(reportId);
    }
}
