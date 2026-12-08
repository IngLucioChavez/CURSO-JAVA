package org.lchavez.patrones.behavior.command.core;

import org.lchavez.patrones.behavior.command.exceptions.EstatusTarjetaException;
//-- Command: contrato de una acción deshacible; el invocador solo conoce esta interfaz.
//-- execute() declara la excepción comprobada; undo() no, porque solo restaura el estado.
//-- Java 8: con 2 métodos ya no es interfaz funcional (no admite lambda).
public interface Command {
    void execute() throws EstatusTarjetaException; //- ejecutar
    void undo(); //- restaurar
}
