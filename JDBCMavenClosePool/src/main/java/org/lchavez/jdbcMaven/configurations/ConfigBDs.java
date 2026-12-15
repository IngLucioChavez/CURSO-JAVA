package org.lchavez.jdbcMaven.configurations;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public enum ConfigBDs {
    POSTGRESQL;

    private final String url;
    private final String username;
    private final String password;

    ConfigBDs(){
        //- obteniendo el archivo de config.properties a través del cargador de la clase
        //- el enum singlenton se conserva pero el método getConnection siempre retornan una nueva instancia de
        //- Connection la cual será manejada en el ambiente externo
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

    public Connection getConection() throws SQLException {
        return DriverManager.getConnection(url,username,password);
    }

}
