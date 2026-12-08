package org.lchavez.patrones.creational.singlenton;
//-- Singleton con enum (Effective Java, Item 3): la JVM garantiza una sola instancia.
// NOTESE! INSTANCIA es el único valor del enum: ese valor es el Singleton.
//-- Resiste reflexión y serialización sin código extra.
//-- Java 5+. No puede extender otra clase; sí puede implementar interfaces.
public enum Configuracion2 {
    INSTANCIA;
    //-- final: estado inmutable, seguro entre hilos.
    private final int puerto;
    private final String app;

    //-- Los constructores de un enum son private de forma implícita.
    //-- Aquí se carga el estado; en un caso real vendría de un archivo o del entorno.
    Configuracion2(){
        puerto = 8080;
        app = "singleton-enum";
    }

    public String getApp() {
        return app;
    }

    public int getPuerto() {
        return puerto;
    }
}
