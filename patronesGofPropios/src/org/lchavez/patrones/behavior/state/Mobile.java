package org.lchavez.patrones.behavior.state;

import java.util.Objects;

public class Mobile {

    private MobileAlertState state;

    public Mobile(){
        state = MobileStates.SOUND;
    }

    public void setState(MobileAlertState state) {
        Objects.requireNonNull(state,"estado nulo");
        this.state = state;
    }

    public void alert(){
        state.alert(this);
    }

    public void pressButton(){
        state.pressButton(this);
    }
}
