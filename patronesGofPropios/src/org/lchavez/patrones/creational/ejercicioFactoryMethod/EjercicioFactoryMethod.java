package org.lchavez.patrones.creational.ejercicioFactoryMethod;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.Message;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationService;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.email.EmailChannelCreator;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.CanalNoIdentificadoException;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.NotificationFail;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.ParametrosInvalidosException;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.push.PushChannelCreator;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.sms.SmsChannelCreator;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.tasks.TareaEnviarMensaje;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.whatsapp.WhatsappChannelCreator;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

/*
 * Simple Factory (idioma de programación, no patrón GoF): un método recibe un parámetro y decide qué crear.
 * Factory Method: se elige una subclase (el creador) y ella decide qué crear.
 */
public class EjercicioFactoryMethod {
    //-- Registro: junta las llaves y el constructor de cada canal en un solo lugar.
    private static final class Registro{
        private final List<String> llaves;
        private final Function<Map<String,Object>, NotificationService> constructor;

        private Registro(List<String> llaves,Function<Map<String,Object>,NotificationService> constructor){
            this.llaves = llaves;
            this.constructor = constructor;
        }

    }
    // NOTESE! Este mapa (texto -> creador) se parece a un Simple Factory: elige por parámetro.
    //-- El Factory Method está en core y en los creadores.

    // NOTESE! Ventaja que se pierde con el mapa: la O. Agregar un canal obliga a editar el main (una línea en el static { }).
    //-- Se conserva: core y los demás paquetes no se tocan; cada canal sigue encapsulado y con su propio creador.
    //-- ¿Por qué un Simple Factory no basta? Porque un método que elige por parámetro no comparte la lógica de validar,
    //-- reintentar y registrar, ni deja que cada canal decida su configuración y su máximo de intentos (hook).
    //-- Eso lo da el Creator con su método plantilla.
    private static final Map<String, Registro> REGISTROS;
    //-- static { }: bloque de inicialización estática; se ejecuta UNA vez al cargar la clase, antes de main.
    //-- Se usa porque hay varias entradas que registrar (en Java 8 no existe Map.of para esto).
    static {
        Map<String, Registro> registros = new HashMap<>();
        registros.put("EMAIL", new Registro(EmailChannelCreator.LLAVES, cfg -> new EmailChannelCreator(
                cfg.get("API_KEY").toString(),
                cfg.get("SMTP").toString(),
                cfg.get("TOKEN").toString(),
                cfg.get("USER_SMTP").toString())));
        registros.put("SMS", new Registro(SmsChannelCreator.LLAVES, cfg -> new SmsChannelCreator(
                cfg.get("API_KEY").toString(),
                cfg.get("URL").toString(),
                cfg.get("TOKEN").toString(),
                puerto(cfg))));
        registros.put("PUSH", new Registro(PushChannelCreator.LLAVES, cfg -> new PushChannelCreator(
                cfg.get("API_KEY").toString(),
                cfg.get("URL").toString(),
                cfg.get("TOKEN").toString())));
        registros.put("WHATSAPP", new Registro(WhatsappChannelCreator.LLAVES, cfg -> new WhatsappChannelCreator(
                cfg.get("API_KEY").toString(),
                cfg.get("URL").toString(),
                cfg.get("TOKEN").toString(),
                puerto(cfg))));
        //- unmodifiableMap: cualquier put/remove posterior lanza UnsupportedOperationException.
        REGISTROS = Collections.unmodifiableMap(registros);
    }

    public static void main(String[] args) {
        /* *USO DE FACTORY METHOD */
        //NotificationService fabricarCanal = new EmailChannelCreator();
        //NotificationService fabricarCanal = new SmsChannelCreator();
        //-- Uso directo: el cliente ya conoce el canal y no necesita el mapa.
        try {
            NotificationService fabricarCanal = new WhatsappChannelCreator("a","a","a",10);
            fabricarCanal.notificar(new Message("5567787333","hola"));
        } catch ( NotificationFail e) {
            System.out.println(e.getMessage());
        }

        /* *USO DE SIMPLE FACTORY*/
        System.out.println();
        Map<String,Object> configuraciones = new HashMap<>();
        try{
            NotificationService canal = resolverPeticion("WHATSAPP",configuraciones);
            canal.notificar(new Message("55665566","mensaje"));
        } catch (CanalNoIdentificadoException | NotificationFail | ParametrosInvalidosException e){
            System.out.println(e.getMessage());
            //-> Faltan variables de configuracion [API_KEY,URL,TOKEN,PORT]
        }

        //- prueba de idempotencia
        try {
            NotificationService servicio = new WhatsappChannelCreator("a","a","a",10);
            Message m = new Message("5567787333","hola");
            servicio.notificar(m);
            servicio.notificar(m);   //-> mensaje [2] ya procesado, se ignora
        } catch (NotificationFail e) {
            System.out.println(e.getMessage());
        }

        System.out.println("====== concurrencia ========");
        //- prueba de concurrencia
        NotificationService servcio2 = new EmailChannelCreator("ABCDEFG","algo.algo.com","123456789","userSMTP");
        Message m = new Message("destino","hola concurrencia");
        //-- CountDownLatch(1): barrera de salida; el contador es cuántos countDown() hacen falta para abrirla.
        // NOTESE! Con CountDownLatch(2) y un solo countDown() la barrera nunca se abre: los hilos esperan para siempre y el programa no termina.
        //-- Sin la barrera, el primer hilo podría terminar antes de que el segundo arranque y la prueba no sería concurrente.
        //-- execute() en lugar de submit(): una excepción inesperada se ve en consola; con submit quedaría oculta en el Future.
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try{
            pool.execute(new TareaEnviarMensaje(servcio2,m,salida));
            pool.execute(new TareaEnviarMensaje(servcio2,m,salida));
            salida.countDown(); //-> abre la barrera: ambos hilos llaman a notificar casi a la vez
        } finally {
            pool.shutdown(); //-- sin shutdown(), el programa no termina
        }

    }

    private static NotificationService resolverPeticion(String canal, Map<String, Object> configuraciones)
            throws CanalNoIdentificadoException {

        if ( canal == null )
            throw new CanalNoIdentificadoException("canal es nulo");

        canal = canal.trim().toUpperCase();

        if( canal.isEmpty() )
            throw new CanalNoIdentificadoException("canal vacío");

        Registro registro = REGISTROS.get(canal);

        if( registro == null )
            throw new CanalNoIdentificadoException("el canal no existe: " + canal);
        // NOTESE! Primero se validan las llaves y después se construye el creador.
        //-- Al revés, cfg.get("X").toString() lanzaría NullPointerException con llaves faltantes.
        NotificationService.faltanConfiguraciones(registro.llaves, configuraciones);

        return registro.constructor.apply(configuraciones);

    }

    private static int puerto(Map<String,Object> configuraciones){
        try{
            return Integer.parseInt(configuraciones.get("PORT").toString().trim());
        } catch (NumberFormatException e){
            throw new ParametrosInvalidosException(String.format("PORT debe ser numérico [%s]",configuraciones.get("PORT")));
        }
    }

}
