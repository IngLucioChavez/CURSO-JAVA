package org.lchavez.patrones.creational.ejercicioFactoryMethod.email;

import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationChannel;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.core.NotificationService;
import org.lchavez.patrones.creational.ejercicioFactoryMethod.exceptions.ParametrosInvalidosException;

import java.util.*;
import java.util.stream.Collectors;
//-- ConcreteCreator: crea EmailChannel con la configuración que recibe en el constructor.
public class EmailChannelCreator extends NotificationService {

    private final Map<String,String> configuraciones;
    //-- Llaves que exige este canal; el main las valida antes de construir el creador.
    //public static final String[] LLAVES = {"API_KEY","SMTP","TOKEN","USER_SMTP"};
    public static final List<String> LLAVES = Collections.unmodifiableList(Arrays.asList("API_KEY","SMTP","TOKEN","USER_SMTP"));
    public EmailChannelCreator(String apiKey, String smtp, String token, String userSmtp) {
        //- requireNonNull con lambda: el lambda solo se ejecuta si el valor es null.
        Objects.requireNonNull(apiKey,()->{throw new ParametrosInvalidosException("apikey nula");});
        Objects.requireNonNull(smtp,()->{throw new ParametrosInvalidosException("smtp nula");});
        Objects.requireNonNull(token,()->{throw new ParametrosInvalidosException("token nula");});
        Objects.requireNonNull(userSmtp,()->{throw new ParametrosInvalidosException("userSmtp nula");});

        if( apiKey.isEmpty() )
            throw new ParametrosInvalidosException("apikey es vacía");
        if( smtp.isEmpty() )
            throw new ParametrosInvalidosException("smtp es vacío");
        if( token.isEmpty() )
            throw new ParametrosInvalidosException("token es vacío");
        if( userSmtp.isEmpty() )
            throw new ParametrosInvalidosException("usersmtp es vacío");

        configuraciones = new HashMap<>();
        configuraciones.put("API_KEY",apiKey);
        configuraciones.put("SMTP",smtp);
        configuraciones.put("TOKEN",token);
        configuraciones.put("USER_SMTP",userSmtp);
    }

    @Override
    protected NotificationChannel createChannel() {
        return new EmailChannel(configuraciones);
    }

}
