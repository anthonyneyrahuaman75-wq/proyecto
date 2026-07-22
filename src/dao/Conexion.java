package dao;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static final String URL =
        "jdbc:sqlserver://localhost:1433;" +
        "databaseName=matricula_db;" +
        "trustServerCertificate=true;" +
        "encrypt=false;";
    private static final String USER = "sa";
    private static final String PASS = "60865826";

    private static Connection instance;

    private Conexion() {}

    public static Connection getInstancia() throws SQLException {
        if (instance == null || instance.isClosed()) {
            instance = DriverManager.getConnection(URL, USER, PASS);
        }
        return instance;
    }

    public static void cerrar() {
        try {
            if (instance != null && !instance.isClosed()) instance.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}