package org.lchavez.patrones.creational.ejercicioFactoryMethod.core;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.NotificationFail;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.ParametrosInvalidosException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

//-- Creator (Factory Method): cada subclase decide qué canal crea; notificar() es la lógica común.
public abstract class NotificationService {
    //-- Factory Method: cada subclase decide qué canal crea.
    protected abstract NotificationChannel createChannel();
    //-- Idempotencia: aquí se guardan los ids de mensajes ya procesados (o en proceso).
    //-- ConcurrentHashMap.newKeySet() (Java 8) es un Set seguro para varios hilos; un HashSet normal se corrompería.
    //-- Idempotencia: repetir notificar() con el mismo Message no duplica el envío; la clave es message.getId().
    // NOTESE! Solo funciona con la MISMA instancia del servicio. Si el main crea un creador nuevo por petición,
    //-- cada uno tiene su propio Set y no deduplica.
    //-- En producción el registro es compartido y persistente (Redis o una base de datos con restricción UNIQUE sobre el id).
    // NOTESE! El Set crece sin límite: espacio O(n) con n mensajes. En producción los ids expiran (TTL).
    //-- Límite: esto evita llamadas repetidas a notificar(). Un reintento interno tras un timeout
    //-- después de enviar solo se evita si el proveedor también recibe message.getId() como clave de idempotencia.
    private final Set<Integer> entregados = ConcurrentHashMap.newKeySet();

    //-- Hook: valor por defecto que una subclase puede sobrescribir.
    protected int maximoDeIntentos(){
        return 3;
    }

    // NOTESE! final: ninguna subclase puede alterar el flujo común (validar, reintentar, registrar).
    public final void notificar(Message message) throws NotificationFail {
        Objects.requireNonNull(message,"referencia a mensaje nula");
        Objects.requireNonNull(message.getDestinatario(),"destinatario nulo");
        Objects.requireNonNull(message.getTexto(),"mesaje nulo");

        if( message.getDestinatario().isEmpty() )
            throw new NotificationFail("destinatario vacío");
        if( message.getTexto().isEmpty() )
            throw new NotificationFail("mensaje vacío");

        NotificationChannel canal = Objects.requireNonNull(createChannel(),"instancia de canal nula");
        int intento = 1;
        boolean enviado = false;
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss - ");
        int maximoIntentos = maximoDeIntentos();
        if( maximoIntentos < 1)
            throw new IllegalStateException("maximoDeIntentos debe ser >= 1");

        // NOTESE! add() devuelve false si el id ya estaba. Comprobar y guardar ocurre en un solo paso atómico.
        //-- Con contains() y luego add() dos hilos podrían pasar la comprobación a la vez y enviar el mensaje dos veces.
        if( !entregados.add(message.getId()) ){
            System.out.println(String.format("mensaje [%s] ya procesado, se ignora", message.getId()));
            return;
        }


        // NOTESE! Idempotencia: un reintento reenvía el mismo mensaje (mismo id).
        //-- Si deliver falló DESPUÉS de enviar (p. ej. timeout), el destinatario lo recibiría duplicado.
        //-- Solución real: el canal o el proveedor deduplican por message.getId() (clave de idempotencia).
        //-- Tiempo: O(k) intentos, k = maximoDeIntentos(); peor caso k × latencia del canal. Espacio: O(1).
        // NOTESE! Concurrencia: el único estado mutable del servicio es "entregados",
        //-- un Set concurrente; el canal se crea por llamada.
        //-- El otro estado compartido es Message.nextId, protegido con AtomicInteger.
        System.out.println(formato.format(LocalDateTime.now()) + "inicio de notificación");
        NotificationFail ultimoError = null;
        try {
            while (intento <= maximoIntentos) {
                try {
                    canal.deliver(message);
                    enviado = true;
                    break;
                } catch (NotificationFail e) {
                    ultimoError = e; //- se conserva la causa
                    System.out.println(formato.format(LocalDateTime.now()) + "intento [" + (intento) + "]");
                    if( intento < maximoIntentos ){            //- después del último intento no tiene sentido esperar
                        long espera = esperaMs(intento);
                        if( espera > 0 ){
                            try {
                                Thread.sleep(espera);
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();   //-- se restaura la bandera
                                break;                                //- si interrumpen, se deja de reintentar
                            }
                        }
                    }
                    intento++;
                }
            }
        } finally {
            //-- finally corre siempre, incluso si deliver lanza una excepción inesperada.
            //-- Si no se envió, se libera el id para que un reintento posterior sí pueda enviarlo.
            if( !enviado )
                entregados.remove(message.getId());
        }
        System.out.println(formato.format(LocalDateTime.now()) + "fin de notificación");

        if( !enviado )
            //- ultimoError se pasa como causa para no perder el error original.
            throw new NotificationFail(
                    String.format("no fue posible envíar la notificación después de %s intentos",maximoIntentos),
                    ultimoError);


    }
    //-- Hook: milisegundos de espera antes del siguiente intento (0 = sin espera).
    //-- Solo devuelve un número; el Thread.sleep lo hace el Creator, no los creadores concretos.
    // NOTESE! Backoff: esperar más tiempo tras cada fallo (1 s, 2 s, 4 s...) evita saturar al proveedor con reintentos inmediatos.
    //-- Es un hook porque cada canal puede tener su propia política; por defecto es 0 y no frena nada.
    protected long esperaMs(int intento){
        return 0;
    }
    // NOTESE! void: si faltan llaves lanza ParametrosInvalidosException; si no lanza nada, todo está completo.
    public static <O> void faltanConfiguraciones(List<String> llaves, Map<String, O> configuraciones){
        String llavesFaltantes = llaves.stream()
                .filter(llave-> !configuraciones.containsKey(llave))
                .collect(Collectors.joining(","));

        if( !(llavesFaltantes.isEmpty()) )
            throw new ParametrosInvalidosException(String.format("Faltan variables de configuracion [%s]",llavesFaltantes));

    }

}
