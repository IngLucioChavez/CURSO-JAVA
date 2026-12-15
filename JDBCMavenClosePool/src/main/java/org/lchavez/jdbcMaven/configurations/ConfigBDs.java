package org.lchavez.jdbcMaven.configurations;

import org.apache.commons.dbcp2.BasicDataSource;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;


//-- enum singleton: una única instancia de POSTGRESQL y, por tanto, un único pool de conexiones para toda la aplicación
public enum ConfigBDs {
    POSTGRESQL;

    // NOTESE! BasicDataSource (Apache Commons DBCP) es el pool: mantiene conexiones físicas abiertas y las reutiliza
    //-- implementa DataSource, la interfaz estándar de JDBC para obtener conexiones
    private final BasicDataSource pool;

    ConfigBDs(){
        //-- config.properties se lee del classpath (src/main/resources); getResourceAsStream retorna null si no lo encuentra
        try(InputStream in = ConfigBDs.class.getClassLoader().getResourceAsStream("config.properties")) {

            if( in == null )
                throw new IllegalStateException("config.properties no está en classpath");

            Properties propiedades = new Properties();
            propiedades.load(in);

            //- configuración del pool de conexiones
            pool = new BasicDataSource();
            pool.setUrl(propiedades.getProperty("config.postgresql.url"));
            pool.setUsername(propiedades.getProperty("config.postgresql.user"));
            pool.setPassword(propiedades.getProperty("config.postgresql.password"));
            pool.setInitialSize(3); //- conexiones iniciales
            pool.setMinIdle(3); //- mínimo de conexiones inactivas, conexiones esperando a ser utilizadas
            pool.setMaxIdle(8); //- máximo de conexiones inactivas
            pool.setMaxTotal(8); //- máximo de conexiones contando activas e inactivas para ser usadas
            pool.setDriverClassName("org.postgresql.Driver");
            // NOTESE! sin maxWait el pool espera indefinidamente si se agotan las conexiones
            //-- con un límite lanza una excepción en lugar de bloquear la aplicación
            pool.setMaxWaitMillis(5000);   //- en versiones recientes: setMaxWait(Duration.ofSeconds(5))

        } catch (IOException e) {
            throw new IllegalStateException("no se pudo leer config.properties",e);
        }

    }

    // NOTESE! getPool() devuelve la implementación (BasicDataSource) solo para poder cerrarla con try-with-resources en main
    //-- getDatasource() devuelve esa misma instancia como DataSource, que es lo que reciben los repositorios para pedir conexiones
    public BasicDataSource getPool(){
        return pool;
    }

    //-- se expone como DataSource (interfaz estándar de JDBC): quien lo usa no depende de la implementación del pool
    public DataSource getDatasource(){
        return pool;
    }

    //-- getNumActive(): conexiones en uso; getNumIdle(): conexiones inactivas disponibles en el pool
    public String estadoPool() {
        return "activas=%d, inactivas=%d".formatted(pool.getNumActive(), pool.getNumIdle());
    }

}
