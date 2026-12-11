package org.lchavez.patrones.structural.proxy;

import org.lchavez.patrones.structural.proxy.core.ReportService;
import org.lchavez.patrones.structural.proxy.core.Role;
import org.lchavez.patrones.structural.proxy.core.User;
import org.lchavez.patrones.structural.proxy.proxies.LazyReportProxy;
import org.lchavez.patrones.structural.proxy.proxies.SecureReportProxy;
import org.lchavez.patrones.structural.proxy.service.RealReportService;

import java.lang.reflect.InvocationHandler;
import java.util.function.Supplier;

public class EjemploProxy {
    public static void main(String[] args) {

        //-- Dos usuarios para comparar: un VIEWER (restringido) y un ADMIN.
        User usuario = new User("lucio",Role.VIEWER);
        User usuario2 = new User("juan",Role.ADMIN);
        User usuario3 = new User("carlos",Role.ADMIN);
        //-- Referencia a constructor: no crea nada todavía, solo indica cómo crearlo.
        Supplier<ReportService> servicio = RealReportService::new;
        String report;
        // NOTESE!
        //-- Un solo proxy virtual compartido: el servicio real aún no existe (no hay conexión).
        ReportService lazy = new LazyReportProxy(servicio);

        try {
            //-- Se encadenan dos proxies: Secure( Lazy( Real ) ). El de protección actúa primero.
            ReportService service = new SecureReportProxy(lazy, usuario);
            //-> VIEWER pide FACTURAS: lanza SecurityException; el real no se crea.
            report = service.generate("FACTURAS");
            System.out.println(report);
        } catch( SecurityException e ){
            System.out.println(e.getMessage());
        }
        System.out.println("---------------------------");
        try {
            //-- Mismo proxy virtual, ahora con un ADMIN.
            ReportService service = new SecureReportProxy(lazy, usuario2);
            //-> ADMIN: pasa la protección; Lazy crea el real (aparece la conexión) y genera el reporte.
            report = service.generate("FACTURAS");
            System.out.println(report);
        } catch( SecurityException e ){
            System.out.println(e.getMessage());
        }
        System.out.println("---------------------------");
        try {
            //-- Tercer caso: otro usuario (carlos) con un SecureReportProxy nuevo, pero reutilizando el MISMO proxy virtual.
            ReportService service = new SecureReportProxy(lazy, usuario3);
            // NOTESE!
            //-> Otro ADMIN, mismo proxy virtual: el servicio real YA existe, así que NO se vuelve a conectar a la base de datos.
            //-- Solo se imprime "generando reporte": la conexión costosa se paga una única vez.
            report = service.generate("FACTURAS");
            System.out.println(report);
        } catch( SecurityException e ){
            System.out.println(e.getMessage());
        }

    }
}
