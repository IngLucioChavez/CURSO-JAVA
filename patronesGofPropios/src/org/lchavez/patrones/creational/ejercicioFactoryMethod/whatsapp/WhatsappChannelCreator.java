package org.lchavez.patrones.creational.ejercicioFactoryMethod.whatsapp;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationChannel;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationService;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.ParametrosInvalidosException;

import java.util.*;
import java.util.stream.Collectors;

//-- ConcreteCreator: crea WhatsappChannel con la configuración que recibe en el constructor.
public class WhatsappChannelCreator extends NotificationService {

    private final Map<String,Object> configuraciones;
    //-- Llaves que exige este canal; el main las valida antes de construir el creador.
    //public static final String[] LLAVES = {"API_KEY","URL","TOKEN","PORT"};
    public static final List<String> LLAVES = Collections.unmodifiableList(Arrays.asList("API_KEY","URL","TOKEN","PORT"));

    public WhatsappChannelCreator(String apiKey, String endPoint, String token, Integer port) {

        //- requireNonNull con lambda: el lambda solo se ejecuta si el valor es null.
        Objects.requireNonNull(apiKey,()->{throw new ParametrosInvalidosException("apikey nula");});
        Objects.requireNonNull(endPoint,()->{throw new ParametrosInvalidosException("endPoint nula");});
        Objects.requireNonNull(token,()->{throw new ParametrosInvalidosException("token nula");});
        Objects.requireNonNull(port,()->{throw new ParametrosInvalidosException("port nula");});

        if( apiKey.isEmpty() )
            throw new ParametrosInvalidosException("apikey es vacía");
        if( endPoint.isEmpty() )
            throw new ParametrosInvalidosException("endpoint es vacía");
        if( token.isEmpty() )
            throw new ParametrosInvalidosException("token es vacía");
        if( port <= 0 )
            throw new ParametrosInvalidosException("port no valido");

        configuraciones = new HashMap<>();
        configuraciones.put("API_KEY",apiKey);
        configuraciones.put("URL",endPoint);
        configuraciones.put("TOKEN",token);
        configuraciones.put("PORT",port);
    }

    @Override
    protected NotificationChannel createChannel() {
        return new WhatsappChannel(configuraciones);
    }
}
