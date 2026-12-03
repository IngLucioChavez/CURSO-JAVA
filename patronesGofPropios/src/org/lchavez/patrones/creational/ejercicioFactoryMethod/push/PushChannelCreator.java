package org.lchavez.patrones.creational.ejercicioFactoryMethod.push;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationChannel;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationService;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.ParametrosInvalidosException;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

//-- ConcreteCreator: crea Pushchannel con la configuración que recibe en el constructor.
public class PushChannelCreator extends NotificationService {

    private final Map<String,String> configuraciones;
    //-- Llaves que exige este canal; el main las valida antes de construir el creador.
    public static final String[] LLAVES = {"API_KEY","URL","TOKEN"};

    public PushChannelCreator(String apiKey, String endpoint, String token) {
        //- requireNonNull con lambda: el lambda solo se ejecuta si el valor es null.
        Objects.requireNonNull(apiKey,()->{throw new ParametrosInvalidosException("apikey nula");});
        Objects.requireNonNull(endpoint,()->{throw new ParametrosInvalidosException("endpoint nula");});
        Objects.requireNonNull(token,()->{throw new ParametrosInvalidosException("token nula");});

        if( apiKey.isEmpty() )
            throw new ParametrosInvalidosException("apikey es vacía");
        if( endpoint.isEmpty() )
            throw new ParametrosInvalidosException("endpoint es vacío");
        if( token.isEmpty() )
            throw new ParametrosInvalidosException("token es vacío");

        configuraciones = new HashMap<>();
        configuraciones.put("API_KEY",apiKey);
        configuraciones.put("URL",endpoint);
        configuraciones.put("TOKEN",token);
    }

    @Override
    protected NotificationChannel createChannel() {
        return new Pushchannel(configuraciones);
    }
    //-- Sobrescribe el hook: Push admite 5 intentos.
    @Override
    protected int maximoDeIntentos() {
        return 5;
    }

}
