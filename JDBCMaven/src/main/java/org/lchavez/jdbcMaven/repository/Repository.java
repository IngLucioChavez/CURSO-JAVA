package org.lchavez.jdbcMaven.repository;

import java.util.Map;

public interface Repository<T> {
    Map<Long,T> listar();
    T buscarId(Long id);
    void modificar(T obj);
    void eliminar(Long id);
}
