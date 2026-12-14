package org.lchavez.jdbcMaven.repository;

import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.lchavez.jdbcMaven.models.Producto;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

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
                        stmt.executeQuery("SELECT idProducto, nombre, precio, creado FROM productos ORDER BY idProducto asc");
        ){
            while (resultSet.next()){
                Producto p = new Producto();

                p.setId(resultSet.getLong("idProducto"));
                p.setNombre(resultSet.getString("nombre"));
                p.setPrecio(resultSet.getBigDecimal("precio"));
                p.setFecha(resultSet.getObject("creado",LocalDateTime.class));

                productos.put(p.getId(),p);
            }

        }
        return productos;
    }

    @Override
    public Producto buscarId(Long id) {
        return null;
    }

    @Override
    public void modificar(Producto obj) {

    }

    @Override
    public void eliminar(Long id) {

    }
}
