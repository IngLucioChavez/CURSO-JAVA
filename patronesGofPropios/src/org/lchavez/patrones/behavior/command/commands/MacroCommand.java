package org.lchavez.patrones.behavior.command.commands;

import org.lchavez.patrones.behavior.command.core.Command;
import org.lchavez.patrones.behavior.command.exceptions.EstatusTarjetaException;
import java.util.ArrayList;
import java.util.List;
//-- Composite de comandos: ejecuta varios como uno solo.
// NOTESE! undo() recorre la lista en orden inverso: se deshace primero lo último que se hizo.
//-- Copia defensiva de la lista recibida.
//-- Limitación: si un comando falla a mitad, los anteriores ya se ejecutaron.
public class MacroCommand implements Command {

    private final List<Command> comandos;

    public MacroCommand(List<Command> comandos){
        this.comandos = new ArrayList<>(comandos);
    }

    @Override
    public void execute() throws EstatusTarjetaException {
        for(Command c: comandos){
            c.execute();
        }
    }

    @Override
    public void undo() {
        for(int i = comandos.size() - 1; i >= 0; i--){
            comandos.get(i).undo();
        }
    }
}
