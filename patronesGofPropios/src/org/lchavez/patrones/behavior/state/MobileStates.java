package org.lchavez.patrones.behavior.state;

public enum MobileStates implements MobileAlertState{
    SILENT("en silencio"){
        @Override
        public void pressButton(Mobile mobile) {
            mobile.setState(VIBRATION);
        }
    },
    SOUND("con sonido"){
        @Override
        public void pressButton(Mobile mobile) {
            mobile.setState(SILENT);
        }
    },
    VIBRATION("vibrando"){
        @Override
        public void pressButton(Mobile mobile) {
            mobile.setState(SOUND);
        }
    };

    private final String event;

    MobileStates(String event){
        this.event = event;
    }

    @Override
    public void alert(Mobile mobile) {
        System.out.println(event);
    }
}
