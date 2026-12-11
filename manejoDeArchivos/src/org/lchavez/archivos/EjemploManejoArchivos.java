package org.lchavez.archivos;

import org.lchavez.archivos.service.ArchivoService;

public class EjemploManejoArchivos {
    public static void main(String[] args) {

        //- nombre del archivo; la carpeta la define ArchivoService
        String nombreArchivo = "ejemplo.txt";

        ArchivoService servicio = new ArchivoService();
        //- primera forma, comentada para no repetir contenido en cada ejecución (append = true)
        //servicio.crearArchivo(nombreArchivo); //-> archivo creado y escrito
        //- segunda forma: escribe en el mismo archivo con PrintWriter
        servicio.crearArchivo2(nombreArchivo); //-> archivo creado y escrito

        //- lectura con BufferedReader (línea por línea) y con Scanner;
        //-- ambas regresan el mismo contenido
        //System.out.println(servicio.leerArchivo(nombreArchivo));
        System.out.println(servicio.leerArchivo2(nombreArchivo));
        // NOTESE! el contenido ya termina en "\n" y println() agrega otro, por eso se ve una línea en blanco al final
        //-> muestra en consola todo el contenido de ejemplo.txt

    }
}
