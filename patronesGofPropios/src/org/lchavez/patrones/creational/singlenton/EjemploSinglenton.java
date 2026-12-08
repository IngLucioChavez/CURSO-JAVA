package org.lchavez.patrones.creational.singlenton;

public class EjemploSinglenton {
    public static void main(String[] args) {

        //- variante - eager
        //-- Se pide la instancia a la clase; nunca se usa new.
        Configuracion config = Configuracion.getInstancia();
        Configuracion config2 = Configuracion.getInstancia();

        System.out.println("misma clase: " + (config2 == config));
        //-> misma clase: true
        System.out.println(config.getApp());
        //-> singleton-eager
        System.out.println(config.getPuerto());
        //-> 8000

        System.out.println();

        //- variante - enum - recomendada por Effective Java
        //-- Se accede directo a INSTANCIA; no hay método getInstancia().
        Configuracion2 conf1 = Configuracion2.INSTANCIA;
        Configuracion2 conf2 = Configuracion2.INSTANCIA;
        System.out.println("misma instancia enum: " + (conf1==conf2));
        //-> misma instancia enum: true
        System.out.println(conf1.getApp());
        //-> singleton-enum
        System.out.println(conf1.getPuerto());
        //-> 8080

    }
}
