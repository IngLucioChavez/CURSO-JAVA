package org.lchavez.jdbcMaven.repository;

import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;

//-- contrato del patrón DAO/Repository: define QUÉ se puede hacer con los datos
//-- cada implementación (ProductoRepository, CategoriaRepository) define CÓMO
public interface Repository<T> {
    Map<Long,T> listar() throws SQLException;
    Optional<T> buscarId(Long id) throws SQLException;
    T guardar(T obj) throws SQLException;
    void eliminar(Long id) throws SQLException;
}
