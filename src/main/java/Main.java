import config.ConexionDB;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = ConexionDB.obtenerConexion()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("¡Conexión exitosa a PostgreSQL en Docker desde Maven!");
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar con la base de datos: " + e.getMessage());
        }
    }
}
