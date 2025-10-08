package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase para gestionar la conexión con la base de datos MySQL.
 */
public class Conexion {
    private Connection con;
    private String base;
    private String url;
    private String user;
    private String password;
    public Conexion(){
        base = "Tiendachuy";
        url = "jdbc:mysql://localhost:3306/" + base;
        user = "root";
        password = "12345678";
   
    }
    /**
     * Retorna una conexión activa a la base de datos.
     * @return Connection
     */
    public Connection getConexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, password);
            //System.out.println("Conexión exitosa a la base de datos.");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: No se encontró el driver JDBC.");
        } catch (SQLException e) {
            System.err.println("Error de conexión SQL: " + e.getMessage());
        }
        return con;
    }
}
