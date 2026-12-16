package org.lchavez.jdbcMaven.repository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

public interface Repository<T> {
    Map<Long,T> listar() throws SQLException;
    Optional<T> buscarId(Long id) throws SQLException;
    T guardar(T obj) throws SQLException;
    void eliminar(Long id) throws SQLException;
    Connection getConnection() throws SQLException;
}
