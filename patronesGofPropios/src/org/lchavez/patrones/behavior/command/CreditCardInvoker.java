package org.lchavez.patrones.behavior.command;

import org.lchavez.patrones.behavior.command.core.Command;
import org.lchavez.patrones.behavior.command.exceptions.EstatusTarjetaException;
import java.util.ArrayDeque;
import java.util.Deque;
//-- Invoker: ejecuta comandos, guarda el historial y permite deshacer y rehacer.
//-- Deque usado como PILA (push/pop): el último ejecutado es el primero que se deshace.
//-- historial: comandos ejecutados; rehacer: comandos deshechos que se pueden repetir.
// NOTESE! run() limpia rehacer: una acción nueva invalida lo que se podía rehacer.
//-- si execute() lanza excepción, el comando no se guarda en el historial.
public class CreditCardInvoker {
    //- Deque (PILA)
    //- Queue (COLA)
    private final Deque<Command> historial = new ArrayDeque<>();
    private final Deque<Command> rehacer = new ArrayDeque<>();
    private Command command;

    public CreditCardInvoker(){
    }

    public void setCommand(Command command) {
        if( command == null )
            throw new IllegalArgumentException("asignación de comando nula");
        this.command = command;
    }

    public void run() throws EstatusTarjetaException {
        if( command == null )
            throw new IllegalStateException("no hay comando asignado");
        command.execute();
        historial.push(command);
        rehacer.clear();
    }

    public void undo(){ //- deshacer
        if( historial.isEmpty() )
            throw new IllegalStateException("nada que deshacer");
        Command c = historial.pop();
        c.undo();
        rehacer.push(c);
    }

    public void redo() throws EstatusTarjetaException { //- rehacer
        if( rehacer.isEmpty() )
            throw new IllegalStateException("nada que rehacer");
        Command c = rehacer.pop();
        c.execute();
        historial.push(c);
    }

}
