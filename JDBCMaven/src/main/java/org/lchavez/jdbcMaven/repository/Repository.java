package org.lchavez.jdbcMaven.repository;

import java.sql.SQLException;
import java.util.Map;

public interface Repository<T> {
    Map<Long,T> listar() throws SQLException;
    T buscarId(Long id);
    void modificar(T obj);
    void eliminar(Long id);
}
