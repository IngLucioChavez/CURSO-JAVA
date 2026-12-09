package org.lchavez.patrones.behavior.state;
//-- Enum que implementa la interfaz: cada constante es un estado, único y sin necesidad de new.
public enum MobileStates implements MobileAlertState{
    // NOTESE!
    //-- Cada constante tiene su propio cuerpo: sobrescribe pressButton con su transición.
    //-> SILENT pasa a VIBRATION, SOUND pasa a SILENT, VIBRATION pasa a SOUND (ciclo cerrado).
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
    //-- final: el mensaje es inmutable; lo fija el constructor del enum.
    private final String event;

    MobileStates(String event){
        this.event = event;
    }

    @Override
    public void alert(Mobile mobile) {
        System.out.println(event);
        //-> Comportamiento común: imprime el mensaje de la constante.
    }
}
