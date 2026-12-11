package org.lchavez.archivos.service;

import java.io.*;
import java.util.Scanner;

/*
 * Servicio para el manejo de archivos de texto con java.io.
 * - File: representa la ruta de un archivo o carpeta, exista o no.
 * - FileWriter: escribe caracteres en un archivo; lo crea si no existe.
 * - BufferedWriter: envuelve a otro escritor y acumula el texto en memoria (buffer)
 *   para escribir en disco menos veces.
 * - PrintWriter: envuelve a otro escritor y agrega print(), println() y printf().
  * - BufferedReader: envuelve a otro lector y lee por líneas con readLine().
  * - Scanner: lee y separa el contenido en partes (tokens) según un delimitador.
 */
public class ArchivoService {

    private static final String ruta = "/Users/lukafran0393/Desktop/CURSOS/java/manejoDeArchivos/src/org/lchavez/archivos/files/";

    public void crearArchivo(String nombre){

        File archivo = new File(ruta.concat(nombre));
        try {
            //- FileWriter abre el archivo en modo agregar (append = true)
            FileWriter escritor = new FileWriter(archivo, true);
            // NOTESE! BufferedWriter "envuelve" al FileWriter
            //-- al cerrarse el buffer, se vacía al archivo y también se cierra el FileWriter;
            //-- esta forma de agregar funciones envolviendo objetos es el patrón Decorator
            try (BufferedWriter buffer = new BufferedWriter(escritor)) {

                buffer.append("Hola lucho")
                        .append("\nEscribiendo en archivo")
                        //-- BufferedWriter también tiene newLine(), que usa el salto de línea del sistema
                        .append("\nfuchis\n");

                //- no hace falta close(): try-with-resources lo hace automáticamente
                //buffer.close();
            }
            System.out.println("archivo creado y escrito"); //-> archivo creado y escrito
        } catch ( IOException e){
            System.out.println("error en creación de archivo y escritura"); //-> error en creación de archivo y escritura (solo si falla)
            e.printStackTrace();
        }

    }
    //- agrega contenido al mismo archivo, ahora usando PrintWriter
    public void crearArchivo2(String nombre){

        File archivo = new File(ruta.concat(nombre));
        try {
            FileWriter escritor = new FileWriter(archivo, true);
            // NOTESE! se envuelve un FileWriter para conservar el modo agregar
            //-- new PrintWriter(archivo) sobrescribiría el contenido;
            //-- en Java 10+ PrintWriter permite indicar la codificación con un Charset,
            //-- por ejemplo: new PrintWriter(archivo, StandardCharsets.UTF_8)  (sobrescribe)
            try (PrintWriter buffer = new PrintWriter(escritor)) {

                //- println() escribe el texto y agrega el salto de línea del sistema
                // NOTESE! los métodos de PrintWriter no lanzan IOException
                //-- si falla la escritura, no se llega al catch;
                //-- el error solo se detecta preguntando con checkError()
                buffer.println("Hola Lucho");
                buffer.println("con PrintWriter");
                buffer.println("parecido al método print()");
                //- printf() escribe con formato; %s se reemplaza por el valor de ruta
                // NOTESE! printf() no agrega salto de línea
                //-- lo siguiente que se escriba quedará pegado después de "]";
                //-- se resuelve agregando %n al final del formato
                buffer.printf("escribiendo en la ruta [%s]%n",ruta);

                //- no hace falta close(): try-with-resources lo hace automáticamente
                //buffer.close();
            }
            System.out.println("archivo creado y escrito"); //-> archivo creado y escrito
        } catch ( IOException e){
            System.out.println("error en creación de archivo y escritura");
            //-> error en creación de archivo y escritura (si no se puede abrir el archivo)
            e.printStackTrace();
        }

    }

    //- lee todo el archivo y regresa su contenido como un solo String, usando BufferedReader
    public String leerArchivo(String nombreArchivo){

        // NOTESE! se usa StringBuilder y no String con +=
        //-- String es inmutable: cada concatenación crea un objeto nuevo;
        //-- StringBuilder modifica un mismo objeto y es más eficiente dentro de un ciclo
        StringBuilder sb = new StringBuilder();
        File archivo = new File(ruta.concat(nombreArchivo));

        try {

            //-- FileReader lee caracteres uno a uno; BufferedReader lo envuelve (Decorator, igual que en la escritura)
            //-- y añade readLine(). En Java 11+: new FileReader(archivo, StandardCharsets.UTF_8)
            try(BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
                //- OJO: este ";" solo es una instrucción vacía, no hace nada y se puede borrar
                ;
                String linea;

                // NOTESE! readLine() regresa la línea SIN el salto de línea y regresa null cuando ya no hay más
                //-- por eso se asigna y se compara en la misma condición;
                //-- el "\n" se agrega manualmente, así el resultado siempre termina con un salto de línea
                while ((linea = lector.readLine()) != null) {
                    sb.append(linea).append("\n");
                }
            }

        // NOTESE! si el archivo no existe se lanza FileNotFoundException (hija de IOException)
        //-- aquí solo se imprime el error y el método regresa "" (String vacío),
        //-- por lo que quien lo llama no puede distinguir "archivo vacío" de "error";
        //-- en un proyecto real se propaga la excepción (throws) o se lanza una propia
        } catch (IOException e) {
            e.printStackTrace();
        }

        return sb.toString();

    }
    //- lee todo el archivo y regresa su contenido como un solo String, ahora usando Scanner
    public String leerArchivo2(String nombreArchivo){

        StringBuilder sb = new StringBuilder();
        File archivo = new File(ruta.concat(nombreArchivo));
        /*
         * try-catch vs try-with-resources
         * - try-catch: solo captura y maneja la excepción; cerrar el recurso es responsabilidad de quien lo abrió
         *   (con close() en un finally, y si se olvida o falla antes, el recurso queda abierto).
         * - try-with-resources: el recurso se declara entre paréntesis y Java llama a close() automáticamente
         *   al salir del bloque, haya o no excepción. El recurso debe implementar AutoCloseable (Java 7+).
         * - se pueden combinar: el catch del mismo try también captura los errores de apertura y de cierre.
         */

        // NOTESE! el Scanner se declara en el try-with-resources, por eso se cierra solo
        //-- new Scanner(File) lanza FileNotFoundException si el archivo no existe
        //-- en Java 10+ permite indicar la codificación: new Scanner(archivo, StandardCharsets.UTF_8)
        try(Scanner scanner = new Scanner(archivo)) {
            // NOTESE! por defecto el delimitador es cualquier espacio en blanco,
            //-- así next() regresaría palabra por palabra y no línea por línea;
            //-- con "\n" cada next() regresa una línea completa
            //-- en Windows las líneas terminan en "\r\n", por lo que es más seguro usar "\\R" (cualquier salto de línea)
            scanner.useDelimiter("\n");
            //- hasNext() pregunta si queda otra parte por leer; next() la regresa
            //-- también existe nextLine(), que no necesita cambiar el delimitador
            while (scanner.hasNext()) {
                sb.append(scanner.next()).append("\n");
            }
        } catch( IOException e ) {
            e.printStackTrace();

        }

        return sb.toString();

    }

}
