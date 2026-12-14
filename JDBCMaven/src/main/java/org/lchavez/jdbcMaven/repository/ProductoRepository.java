package org.lchavez.jdbcMaven.repository;

import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.lchavez.jdbcMaven.models.Producto;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class ProductoRepository implements Repository<Producto>{

    private final Connection con;

    public ProductoRepository() throws SQLException {
        con = ConfigBDs.POSTGRESQL.getConection();
    }

    @Override
    public Map<Long, Producto> listar() throws SQLException {

        Map<Long,Producto> productos = new LinkedHashMap<>();
        try(
                Statement stmt = con.createStatement();
                ResultSet resultSet =
                        stmt.executeQuery("SELECT " +
                                "idproducto, nombre, precio, creado " +
                                "FROM productos ORDER BY idproducto asc");
        ){
            while (resultSet.next()){
                Producto p = Producto.crearProducto(resultSet);
                productos.put(p.getId(),p);
            }

        }
        return productos;
    }

    @Override
    public Optional<Producto> buscarId(Long id) throws SQLException {

        Producto p = null;

        try(
            PreparedStatement stmt = con.prepareStatement(
                    "SELECT idproducto, nombre, creado, precio FROM productos WHERE idproducto = ?");
        ){
            stmt.setLong(1,id);
            ResultSet resultado = stmt.executeQuery();
            if( resultado.next() ){
                p = Producto.crearProducto(resultado);
                return Optional.of(p);
            }
        }

        return Optional.empty();
    }

    @Override
    public void modificar(Producto obj) {

    }

    @Override
    public void eliminar(Long id) {

    }
}
