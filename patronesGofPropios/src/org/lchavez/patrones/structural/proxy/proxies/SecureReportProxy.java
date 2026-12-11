package org.lchavez.patrones.structural.proxy.proxies;

import org.lchavez.patrones.structural.proxy.core.ReportService;
import org.lchavez.patrones.structural.proxy.core.Role;
import org.lchavez.patrones.structural.proxy.core.User;

import java.util.*;

//-- PROXY DE PROTECCIÓN: decide si la llamada llega al servicio real según el rol del usuario.
public class SecureReportProxy implements ReportService{

    //-- Objeto protegido: puede ser el real u otro proxy (por eso se pueden encadenar).
    private final ReportService reportService;
    private final User user;
    //-- Reportes que solo puede pedir un ADMIN. En producción vendrían de configuración.
    private final static Set<String> restrictedReports = new HashSet<>(Arrays.asList("NOMINAS","FACTURAS"));

    public SecureReportProxy(ReportService reportService, User user){
        Objects.requireNonNull(reportService,"servicio de reporte nulo");
        Objects.requireNonNull(user,"usuario nulo");
        this.reportService = reportService;
        this.user = user;
    }

    @Override
    public String generate(String reportId) {
        //-- Valida antes de comprobar permisos: no se consulta el Set con datos inválidos.
        Objects.requireNonNull(reportId,"tipo de reporte nulo");
        if( reportId.trim().isEmpty() )
            throw new IllegalArgumentException("tipo de reporte vacío");

        // NOTESE!
        //-- Si no hay permiso se lanza la excepción y NUNCA se llega al servicio real (ni siquiera se crea).
        if( restrictedReports.contains(reportId) && user.getRole() != Role.ADMIN )
            throw new SecurityException("tipo de usuario no permitido");

        //-- Con permiso: delega en el servicio protegido.
        return reportService.generate(reportId);
    }
}
