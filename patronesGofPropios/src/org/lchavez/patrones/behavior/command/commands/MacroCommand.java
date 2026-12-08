package org.lchavez.patrones.behavior.command;

import org.lchavez.patrones.behavior.command.core.Command;

import java.util.ArrayList;
import java.util.List;

public class MacroCommand implements Command {

    private final List<Command> comandos = new ArrayList<>();

    @Override
    public void execute() {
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
