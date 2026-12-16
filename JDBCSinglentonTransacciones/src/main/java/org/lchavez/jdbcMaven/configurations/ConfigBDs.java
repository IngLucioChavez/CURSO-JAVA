package org.lchavez.jdbcMaven.configurations;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
//-- un enum es la forma más simple de implementar un singleton en Java:
//-- la JVM garantiza que POSTGRESQL se instancia una sola vez
public enum ConfigBDs {
    POSTGRESQL;

    private final String url;
    private final String username;
    private final String password;
    // NOTESE! este atributo no puede ser final
    //-- se asigna hasta que se pide por primera vez (lazy)
    //-- y se reasigna si la conexión fue cerrada
    private Connection conection;

    ConfigBDs(){

        try(InputStream in = ConfigBDs.class.getClassLoader().getResourceAsStream("config.properties")) {
            if( in == null )
                throw new IllegalStateException("config.properties no esta en classpath");
            Properties propiedades = new Properties();
            propiedades.load(in);

            url = propiedades.getProperty("config.postgresql.url");
            username = propiedades.getProperty("config.postgresql.user");
            password = propiedades.getProperty("config.postgresql.password");
        } catch (FileNotFoundException e) {
            throw new RuntimeException("no se encuntra el archivo de configuración " + Paths.get("").toAbsolutePath().toString(),e);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(),e);
        }

    }
    // NOTESE! synchronized protege la CREACIÓN de la conexión, no la transacción
    //-- evita que dos hilos vean null al mismo tiempo y creen dos conexiones,
    //-- pero si dos hilos la usan a la vez, el commit de uno puede confirmar lo del otro
    public synchronized Connection getConection() throws SQLException {
        if( conection == null || conection.isClosed() ){
            conection = DriverManager.getConnection(url,username,password);
        }
        return conection;
    }

}
