package org.lchavez.patrones.creational.singlenton;
//-- Singleton eager: la instancia se crea al cargar la clase.
//-- final: impide que una subclase rompa la unicidad.
public final class Configuracion {
    //-- static final: una sola referencia, creada una vez por la JVM (thread-safe).
    private static final Configuracion INSTANCIA = new Configuracion();
    //-- final: estado inmutable, por eso es seguro compartirlo entre hilos.
    private final int puerto = 8000;
    private final String app = "singleton-eager";

    // NOTESE! constructor private: nadie fuera de la clase puede hacer new.
    //-- Durante la inicialización estática INSTANCIA todavía es null: la primera creación pasa.
    //-- Si alguien lo invoca por reflexión después, INSTANCIA ya existe y se rechaza.
    //-- Limitación: la serialización crearía otra instancia (habría que implementar readResolve()).
    private Configuracion(){
        if( INSTANCIA != null )
            throw new IllegalStateException("ya existe instancia configuración");
    }
    //-- Punto de acceso global a la única instancia.
    public static Configuracion getInstancia(){
        return INSTANCIA;
    }

    public String getApp() {
        return app;
    }

    public int getPuerto() {
        return puerto;
    }
}
