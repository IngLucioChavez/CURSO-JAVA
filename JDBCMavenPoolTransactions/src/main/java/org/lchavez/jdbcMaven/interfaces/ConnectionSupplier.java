package org.lchavez.jdbcMaven.interfaces;

import java.sql.Connection;
import java.sql.SQLException;

// NOTESE! es igual a un Supplier, pero su get() permite lanzar SQLException
//-- así un fallo del pool llega a quien llama sin envolverse en una RuntimeException
@FunctionalInterface
public interface ConnectionSupplier {
    Connection get() throws SQLException;
}
