package org.lchavez.patrones.structural.proxy.core;

import java.util.Objects;

//-- Dato inmutable: final y campos final; el proxy puede confiar en que su rol no cambia.
public final class User {

    private final String name;
    private final Role role;

    //-- Falla pronto: nombre y rol obligatorios y nombre no vacío.
    public User(String name, Role role) {
        Objects.requireNonNull(name,"nombre nulo");
        Objects.requireNonNull(role,"rol nulo");

        if( name.trim().isEmpty() )
            throw new IllegalArgumentException("nombre vacío");

        this.name = name;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }
}
