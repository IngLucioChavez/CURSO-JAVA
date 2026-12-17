package org.lchavez.jdbcMaven.services;

import org.lchavez.jdbcMaven.Exceptions.ServiceException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface Service<T> {

    List<T> consultaGeneral() throws SQLException;
    Optional<T> consultaPorId(Long id) throws SQLException, ServiceException;
    T crearRegistro(T obj) throws SQLException, ServiceException;
    T actualizarRegistro(T obj) throws SQLException, ServiceException;
    T eliminacionLogica(Long id) throws SQLException, ServiceException;
    T elminacionFisica(Long id) throws SQLException, ServiceException;

}
