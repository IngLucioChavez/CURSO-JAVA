package org.lchavez.jdbcMaven.repository;

import org.lchavez.jdbcMaven.models.Categoria;
import org.lchavez.jdbcMaven.models.Producto;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

//-- patrón DAO/Repository: la única clase que conoce SQL y JDBC para Producto
//-- la transacción la controla el service, aquí solo se ejecuta el SQL
public class ProductoRepository implements Repository<Producto>{

    // NOTESE! el repositorio NUNCA hace commit, rollback ni close
    //-- la transacción la controla el service, así varias operaciones
    //-- pueden entrar en la misma transacción usando la misma conexión
    private final Connection con;

    public ProductoRepository(Connection con) {
        this.con = con;
    }

    @Override
    public Map<Long, Producto> listar() throws SQLException {

        String sql = "SELECT p.idproducto, p.nombre, p.precio, p.creado, p.sku, c.descripcion, c.id_categoria " +
                "FROM productos as p " +
                "INNER JOIN categorias as c on c.id_categoria = p.id_categoria " +
                "WHERE p.estatus = true " +
                "ORDER BY idproducto ASC";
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

        String sql = "SELECT p.idproducto, p.nombre, p.creado, p.precio, p.sku, c.id_categoria, c.descripcion " +
                "FROM productos as p " +
                "INNER JOIN categorias as c on c.id_categoria = p.id_categoria " +
                "WHERE idproducto = ? AND p.estatus = true";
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
    public Producto guardar(Producto obj) throws SQLException {

        // NOTESE! el id decide la operación: mayor a 0 es UPDATE, de lo contrario INSERT
        //-- por eso el service valida el id antes de llamar a guardar()
        boolean update = obj.getId() != null && obj.getId() > 0;

        String sql = update
                ? "UPDATE productos SET nombre=?, precio=?, id_categoria=?, sku=?, estatus=? WHERE idproducto=?"
                : "INSERT INTO productos(nombre,precio,id_categoria,sku,creado) values (?,?,?,?,?)";

        try(
                PreparedStatement statement = update
                    ? con.prepareStatement(sql)
                    //- el 2do parámetro especifica qué columnas retornar después del insert
                    : con.prepareStatement(sql,new String[]{"idproducto"})
        ){
            statement.setString(1,obj.getNombre());
            statement.setBigDecimal(2,obj.getPrecio());
            statement.setLong(3,obj.getCategoria().getId());
            statement.setString(4,obj.getSku());

            if( update ){
                statement.setBoolean(5,obj.isVisible());
                statement.setLong(6,obj.getId());
            } else {
                LocalDateTime fecha = obj.getFecha() != null ? obj.getFecha() : LocalDateTime.now();
                statement.setTimestamp(5,Timestamp.valueOf(fecha));
            }
            int filasAfectadas = statement.executeUpdate();

            // NOTESE! un UPDATE que no encuentra el id no falla, solo regresa 0
            //-- sin esta excepción, el service haría commit como si todo hubiera salido bien
            if( update && filasAfectadas == 0 )
                throw new SQLException("no existe registro con id[%s]".formatted(obj.getId()));

            //-- "SELECT LAST_INSERT_ID() as id" para MySQL está consulta retorna el último id insertado
            //-- getGeneratedKeys() retorna el id generado por el insert
            //-- en PostgreSQL el driver lo resuelve agregando RETURNING "idproducto" al INSERT
            if( !update ) //- fue un Insert
                try(ResultSet keys = statement.getGeneratedKeys()){
                    if( keys.next() )
                        // NOTESE! el rollback deshace los cambios en la BD, no en los objetos Java
                        //-- si la transacción falla después, obj conserva un id que no existe en la tabla
                        obj.setId(keys.getLong("idproducto"));
                }

            return obj;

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

        Categoria categoria = new Categoria(
                result.getLong("id_categoria"),
                result.getString("descripcion")
        );

        Producto p = new Producto(
                result.getObject("creado", LocalDateTime.class),
                result.getLong("idproducto"),
                result.getString("nombre"),
                result.getBigDecimal("precio")
        );
        p.setCategoria(categoria);
        p.setSku(result.getString("sku"));
        // NOTESE! es true porque todas las consultas filtran por estatus = true
        //-- si se agrega una consulta que traiga inactivos, hay que leer la columna
        p.setEstatus(true);

        return p;
    }

}
