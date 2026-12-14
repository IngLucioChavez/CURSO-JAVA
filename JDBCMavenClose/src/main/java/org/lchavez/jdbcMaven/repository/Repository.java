package org.lchavez.jdbcMaven.repository;

import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

public interface Repository<T> {
    Map<Long,T> listar() throws SQLException;
    Optional<T> buscarId(Long id) throws SQLException;
    void guardar(T obj) throws SQLException;
    void eliminar(Long id) throws SQLException;
}
