package org.lchavez.patrones.behavior.state;

import java.util.Objects;
//-- Contexto: guarda el estado actual y le delega el comportamiento. No tiene if/switch.
public class Mobile {
    //-- Depende de la interfaz, no del enum: se pueden añadir estados sin tocar Mobile.
    private MobileAlertState state;

    public Mobile(){
        state = MobileStates.SOUND;
        //-> Estado inicial: SOUND.
    }

    public void setState(MobileAlertState state) {
        //-- Falla pronto si llega un estado nulo, para no romper luego en alert().
        Objects.requireNonNull(state,"estado nulo");
        this.state = state;
    }
    // NOTESE!
    //-- Se pasa this al estado para que él pueda llamar a setState y decidir el siguiente estado.
    public void alert(){
        state.alert(this);
    }

    public void pressButton(){
        state.pressButton(this);
    }
}
