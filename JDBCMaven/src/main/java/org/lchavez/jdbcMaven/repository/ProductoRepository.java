package org.lchavez.jdbcMaven.repository;

import org.lchavez.jdbcMaven.models.Producto;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class ProductoRepository implements Repository<Producto>{

    private final Connection con;

    public ProductoRepository(Connection con) throws SQLException {
        this.con = con;
    }

    @Override
    public Map<Long, Producto> listar() throws SQLException {

        String sql = "SELECT idproducto, nombre, precio, creado FROM productos ORDER BY idproducto ASC";
        Map<Long,Producto> productos = new LinkedHashMap<>();
        try(
                Statement stmt = con.createStatement();
                ResultSet resultSet = stmt.executeQuery(sql);
        ){
            while (resultSet.next()){
                Producto p = crearProducto(resultSet);
                productos.put(p.getId(),p);
            }

        }
        return productos;
    }

    @Override
    public Optional<Producto> buscarId(Long id) throws SQLException {

        Producto p = null;
        String sql = "SELECT idproducto, nombre, creado, precio FROM productos WHERE idproducto = ?";
        try(
            PreparedStatement stmt = con.prepareStatement(sql);
        ){
            stmt.setLong(1,id);
            try( ResultSet resultado = stmt.executeQuery(); ) {
                if (resultado.next()) {
                    return Optional.of(crearProducto(resultado));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public void guardar(Producto obj) throws SQLException {

        boolean update = obj.getId() != null && obj.getId() > 0;

        String sql = update
                ? "UPDATE productos SET nombre=?, precio=? WHERE idproducto=?"
                : "INSERT INTO productos(nombre,precio,creado) values (?,?,?)";

        try(
                PreparedStatement statement = update
                    ? con.prepareStatement(sql)
                    //- inidicando las columnas que debe regresar al momento de ejecutar el query
                    : con.prepareStatement(sql,new String[]{"idproducto"})
        ){
            statement.setString(1,obj.getNombre());
            statement.setBigDecimal(2,obj.getPrecio());

            if( update ){
                statement.setLong(3,obj.getId());
            } else {
                //- obteniendo o asignando LocalDateTime y asignándolo como un timestamp
                LocalDateTime fecha = obj.getFecha() != null ? obj.getFecha() : LocalDateTime.now();
                statement.setTimestamp(3,Timestamp.valueOf(fecha));
            }
            //- executeUpdate regresa el número de filas afectadas
            int filasAfectadas = statement.executeUpdate();

            if( update && filasAfectadas == 0 )
                throw new SQLException("no existe registro con id[%s]".formatted(obj.getId()));

            //- obteniendo los valores de los campos esperados al momento de ejecutar la query
            if( !update )
                try(ResultSet keys = statement.getGeneratedKeys()){
                    if( keys.next() )
                        obj.setId(keys.getLong("idproducto"));
                }

        }


    }

    @Override
    public void eliminar(Long id) throws SQLException {

        String sql = "DELETE FROM productos where idproducto=?";

        try(
            PreparedStatement statement = con.prepareStatement(sql);
        ){
            statement.setLong(1,id);
            int filasAfectadas = statement.executeUpdate();

            if( filasAfectadas <= 0 )
                throw new SQLException("eliminación fallida para el registro con id [%s]".formatted(id));

        }

    }

    public static Producto crearProducto(ResultSet result) throws SQLException {
        return new Producto(
                result.getObject("creado", LocalDateTime.class),
                result.getLong("idproducto"),
                result.getString("nombre"),
                result.getBigDecimal("precio")
        );
    }

}
