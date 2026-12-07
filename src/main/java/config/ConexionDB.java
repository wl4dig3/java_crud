package config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionDB {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConexionDB.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception e) {
            System.out.println("Aviso: Usando variables de entorno del servidor.");
        }
    }

    public static Connection obtenerConexion() throws SQLException {
        String url = System.getenv("DB_URL") != null ? System.getenv("DB_URL") : properties.getProperty("db.url");
        String user = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : properties.getProperty("db.user");
        String pass = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : properties.getProperty("db.password");

        if (url == null || user == null || pass == null) {
            throw new SQLException("Faltan credenciales de base de datos (DB_URL, DB_USER, DB_PASSWORD).");
        }
        return DriverManager.getConnection(url, user, pass);
    }
}
