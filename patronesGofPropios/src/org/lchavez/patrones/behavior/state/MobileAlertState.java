package org.lchavez.patrones.behavior.state;

public interface MobileAlertState {
    void alert(Mobile context);
    void pressButton(Mobile context);
}
