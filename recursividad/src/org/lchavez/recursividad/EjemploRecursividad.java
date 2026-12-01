package org.lchavez.recursividad;

import org.lchavez.recursividad.models.Componente;

import java.util.stream.Stream;

public class EjemploRecursividad {
    public static void main(String[] args) {

        Componente pc = new Componente("gabinete pc");
        Componente poder = new Componente("fuente poder 700w");
        Componente placaMadre = new Componente("placa madre Asus sockets AMD");
        Componente cpu = new Componente("cpu amd ryzen 5 2800");
        Componente ventilador = new Componente("ventilador cpu");
        Componente disipador = new Componente("disipador");
        Componente tv = new Componente("Nvidia rtx 3080 8GB");
        Componente gpu = new Componente("nvidia gpu rtx");
        Componente gpuRam = new Componente("4GB Ram");
        Componente gpuRam2 = new Componente("4GB Ram");
        Componente gpuVentiladores = new Componente("ventiladores");
        Componente ram = new Componente("memoria RAM 32 GB");
        Componente discoDuro = new Componente("SSD 2TB");

        cpu.addComponente(ventilador)
                .addComponente(disipador);

        tv.addComponente(gpu).addComponente(gpuRam).addComponente(gpuRam2).addComponente(gpuVentiladores);

        placaMadre.addComponente(cpu).addComponente(tv).addComponente(ram).addComponente(discoDuro);

        pc.addComponente(poder).addComponente(placaMadre).addComponente(new Componente("teclado"))
                .addComponente(new Componente("mouse"));

        metodoRecursivoStream(pc,0)
                .forEach(c->{
                    System.out.println("\t".repeat(c.getNivel()) + " " + c.getNombre());
                });

    }
    //- metodoRecursivoStream: aplana el árbol en un solo Stream<Componente> (preorden)
    public static Stream<Componente> metodoRecursivoStream(Componente c, int nivel){
        // NOTESE! este método modifica el objeto recibido (efecto secundario).
        //-- setNivel cambia el estado de c, no es una función pura.
        //-- Si se llama dos veces con el mismo nivel inicial el resultado es el mismo, pero no es seguro con hilos.
        c.setNivel(nivel);
        return Stream.concat(Stream.of(c),
                c.getHijos()
                    .stream()
                    .flatMap(hijo-> metodoRecursivoStream(hijo, nivel+1))
        );


    }
    //- metodoRecursivo: recorrido en preorden (primero el padre, luego los hijos), versión imperativa
    public static void metodoRecursivo(Componente c, int nivel){
        System.out.println("\t".repeat(nivel) + c.getNombre());
        //- caso base: un nodo sin hijos no entra al for, así termina la recursión
        // NOTESE! no hay un "return" explícito del caso base.
        //-- El caso base es implícito: cuando la lista está vacía el for no itera y no hay más llamadas.
        if( c.tieneHijos() ){
            for(Componente hijo: c.getHijos()){
                //- caso recursivo: misma operación, un nivel más profundo
                metodoRecursivo(hijo, nivel + 1);
            }
        }
    }

}
