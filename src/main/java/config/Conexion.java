package config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Proveedor de conexiones JDBC configurado fuera del código fuente
 * (variables de entorno, JNDI en context.xml o db.properties).
 */
public final class Conexion {

    private static volatile DataSource jndiDataSource;

    private Conexion() {
    }

    public static Connection getConexion() throws SQLException {
        String envUrl = System.getenv("DB_URL");
        String envUser = System.getenv("DB_USER");
        String envPass = System.getenv("DB_PASSWORD");
        if (envUrl != null && !envUrl.isBlank() && envUser != null) {
            loadDriver();
            return DriverManager.getConnection(envUrl, envUser, envPass != null ? envPass : "");
        }

        DataSource ds = lookupDataSource();
        if (ds != null) {
            return ds.getConnection();
        }

        String jndiUrl = lookupEnv("java:comp/env/dbUrl");
        String jndiUser = lookupEnv("java:comp/env/dbUser");
        String jndiPass = lookupEnv("java:comp/env/dbPassword");
        if (jndiUrl != null && !jndiUrl.isBlank() && jndiUser != null) {
            loadDriver();
            return DriverManager.getConnection(jndiUrl, jndiUser, jndiPass != null ? jndiPass : "");
        }

        Properties props = loadProperties();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String pass = props.getProperty("db.password", "");
        if (url != null && user != null) {
            loadDriver();
            return DriverManager.getConnection(url, user, pass);
        }

        throw new SQLException(
                "No se encontró configuración de base de datos (DB_URL, JNDI o db.properties).");
    }

    private static DataSource lookupDataSource() {
        if (jndiDataSource != null) {
            return jndiDataSource;
        }
        try {
            Object obj = new InitialContext().lookup("java:comp/env/jdbc/mercadolibre");
            if (obj instanceof DataSource ds) {
                jndiDataSource = ds;
                return ds;
            }
        } catch (NamingException ignored) {
            // Se continúa con los parámetros JNDI Environment o db.properties
        }
        return null;
    }

    private static String lookupEnv(String name) {
        try {
            Object val = new InitialContext().lookup(name);
            return val != null ? val.toString() : null;
        } catch (NamingException ignored) {
            return null;
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = Conexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
            // Se ignora si no existe db.properties en el classpath
        }
        return props;
    }

    private static void loadDriver() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de MySQL", e);
        }
    }
}
