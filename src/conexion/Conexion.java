package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexion {

    private static final String URL = "jdbc:sqlite:bd_personas.db";

    public static Connection conectar() {
        Connection con = null;
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(URL);
            // Activa las llaves foráneas en SQLite
            try (Statement st = con.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
        } catch (ClassNotFoundException e) {
            System.out.println("No se encontró el driver SQLite: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
        return con;
    }
    
    public static void crearTablas() {
        String sqlPersona = "CREATE TABLE IF NOT EXISTS Persona ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombres TEXT NOT NULL, "
                + "correo TEXT, "
                + "telefono TEXT)";

        String sqlCita = "CREATE TABLE IF NOT EXISTS Cita ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "persona_id INTEGER NOT NULL, "
                + "fecha TEXT NOT NULL, "
                + "hora TEXT NOT NULL, "
                + "motivo TEXT, "
                + "estado TEXT NOT NULL DEFAULT 'Pendiente', "
                + "FOREIGN KEY (persona_id) REFERENCES Persona(id) ON DELETE CASCADE)";

        String sqlUsuario = "CREATE TABLE IF NOT EXISTS Usuario ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre TEXT NOT NULL, "
                + "clave TEXT NOT NULL, "
                + "rol TEXT NOT NULL DEFAULT 'admin')";

        String sqlAdmin = "INSERT INTO Usuario (nombre, clave, rol) "
                + "SELECT 'admin', 'admin123', 'admin' "
                + "WHERE NOT EXISTS (SELECT 1 FROM Usuario WHERE nombre = 'admin')";

        try (Connection con = conectar();
             Statement st = con.createStatement()) {
            st.execute(sqlPersona); // primero Persona, porque Cita depende de ella
            st.execute(sqlCita);
            st.execute(sqlUsuario);
            st.execute(sqlAdmin);   // crea el usuario admin si no existe
        } catch (SQLException e) {
            System.out.println("Error al crear tablas: " + e.getMessage());
        }
    }
}