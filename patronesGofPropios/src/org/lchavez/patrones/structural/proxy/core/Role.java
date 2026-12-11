package org.lchavez.patrones.structural.proxy.core;

//-- Rol del usuario: la protección se decide con él (ADMIN puede todo; VIEWER, no los reportes restringidos).
public enum Role {
    ADMIN,
    VIEWER
}
