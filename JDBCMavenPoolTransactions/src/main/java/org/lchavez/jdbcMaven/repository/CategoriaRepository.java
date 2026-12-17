package org.lchavez.jdbcMaven.repository;

import org.lchavez.jdbcMaven.models.Categoria;
import javax.sql.DataSource;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

//-- patrón DAO/Repository: la única clase que conoce SQL y JDBC para Categoria
//-- la transacción la controla el service, aquí solo se ejecuta el SQL
public class CategoriaRepository implements Repository<Categoria>{
    //-- el repositorio usa la conexión pero no es su dueño
    //-- no hace commit, rollback ni close: eso le corresponde a quien la creó
    private final Connection con;

    public CategoriaRepository(Connection con){
        this.con = con;
    }

    @Override
    public Map<Long, Categoria> listar() throws SQLException {

        String sql = "SELECT id_categoria, descripcion FROM categorias WHERE estatus=true";
        Map<Long,Categoria> resultado = new HashMap<>();

        try(
            Statement statement = con.createStatement();
            ResultSet result = statement.executeQuery(sql);
        ){
            while(result.next()){
                Categoria c = new Categoria();
                c.setId(result.getLong("id_categoria"));
                c.setNombre(result.getString("descripcion"));
                resultado.put(c.getId(),c);
            }
        }

        return resultado;
    }

    @Override
    public Optional<Categoria> buscarId(Long id) throws SQLException {

        String sql = "SELECT descripcion, id_categoria FROM categorias WHERE id_categoria = ? LIMIT 1";

        try(
            PreparedStatement statement = con.prepareStatement(sql);
        ){
            statement.setLong(1,id);
            try(
                ResultSet resultSet = statement.executeQuery()
            ){
                if( resultSet.next() ){
                    return Optional.of(crearCategoria(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public Categoria guardar(Categoria obj) throws SQLException {

        String sql = "INSERT INTO categorias(descripcion) VALUES (?)";

        if( obj.getId() != 0 )
            throw new SQLException("error la categoria ya existe");

        try(
            PreparedStatement statement = con.prepareStatement(sql,new String[]{"id_categoria"});
        ){
            statement.setString(1,obj.getNombre());
            int filasAfectadas = statement.executeUpdate();

            if( filasAfectadas == 0 )
                throw new SQLException("no se ejecuto inserción de categoria");

            try(
                ResultSet keys = statement.getGeneratedKeys();
            ){
                if( keys.next() ){
                    obj.setId(keys.getLong("id_categoria"));
                }
            }

        }

        return obj;

    }

    @Override
    public void eliminar(Long id) throws SQLException {

        String sql = "DELETE FROM categorias WHERE id_categoria = ?";

        try( PreparedStatement statement = con.prepareStatement(sql); ){
            statement.setLong(1,id);

            int filasAfectadas = statement.executeUpdate();

            if( filasAfectadas == 0 )
                throw new SQLException("delete no ejecutado para categoria con id [%s]".formatted(id));

        }

    }

    private Categoria crearCategoria(ResultSet resultSet) throws SQLException {
        Categoria c = new Categoria();
        c.setNombre(resultSet.getString("descripcion"));
        c.setId(resultSet.getLong("id_categoria"));
        return c;
    }

}
