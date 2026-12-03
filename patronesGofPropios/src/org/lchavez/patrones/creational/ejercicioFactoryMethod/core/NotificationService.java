package org.lchavez.patrones.creational.ejercicioFactoryMethod.core;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.NotificationFail;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.ParametrosInvalidosException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
//-- Creator (Factory Method): cada subclase decide qué canal crea; notificar() es la lógica común.
public abstract class NotificationService {
    //-- Factory Method: cada subclase decide qué canal crea.
    protected abstract NotificationChannel createChannel();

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

        System.out.println(formato.format(LocalDateTime.now()) + "inicio de notificación");
        while(intento <= maximoDeIntentos()){
            try{
                canal.deliver(message);
                enviado = true;
                break;
            } catch (NotificationFail e) {
                System.out.println(formato.format(LocalDateTime.now()) + "intento ["+ (intento++) +"]");
            }
        }
        System.out.println(formato.format(LocalDateTime.now()) + "fin de notificación");

        if( !enviado )
            throw new NotificationFail(String.format("no fue posible envíar la notificación después de %s intentos",maximoDeIntentos()));


    }
    // NOTESE! void: si faltan llaves lanza ParametrosInvalidosException; si no lanza nada, todo está completo.
    public static <O> void faltanConfiguraciones(String[] llaves, Map<String, O> configuraciones){
        String llavesFaltantes = Arrays.stream(llaves)
                .filter(llave-> !configuraciones.containsKey(llave))
                .collect(Collectors.joining(","));

        if( !(llavesFaltantes.isEmpty()) )
            throw new ParametrosInvalidosException(String.format("Faltan variables de configuracion [%s]",llavesFaltantes));

    }

}
