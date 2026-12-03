package dao;

import conexion.Conexion;
import modelo.Cita;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    // CREATE
    public boolean insertar(Cita c) {
        String sql = "INSERT INTO Cita (persona_id, fecha, hora, motivo, estado) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getPersonaId());
            ps.setString(2, c.getFecha());
            ps.setString(3, c.getHora());
            ps.setString(4, c.getMotivo());
            ps.setString(5, c.getEstado());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar cita: " + e.getMessage());
            return false;
        }
    }

    // READ (incluye el nombre de la persona)
    public List<Cita> listar() {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.id, c.persona_id, p.nombres, c.fecha, c.hora, "
                + "c.motivo, c.estado "
                + "FROM Cita c JOIN Persona p ON p.id = c.persona_id "
                + "ORDER BY c.fecha, c.hora";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cita c = new Cita(
                        rs.getInt("id"),
                        rs.getInt("persona_id"),
                        rs.getString("fecha"),
                        rs.getString("hora"),
                        rs.getString("motivo"),
                        rs.getString("estado"));
                c.setNombrePersona(rs.getString("nombres"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar citas: " + e.getMessage());
        }
        return lista;
    }

    // UPDATE
    public boolean actualizar(Cita c) {
        String sql = "UPDATE Cita SET persona_id = ?, fecha = ?, hora = ?, "
                + "motivo = ?, estado = ? WHERE id = ?";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getPersonaId());
            ps.setString(2, c.getFecha());
            ps.setString(3, c.getHora());
            ps.setString(4, c.getMotivo());
            ps.setString(5, c.getEstado());
            ps.setInt(6, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar cita: " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Cita WHERE id = ?";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar cita: " + e.getMessage());
            return false;
        }
    }

    // Revisa si ya hay una cita activa en esa fecha y hora.
    // idExcluir sirve al editar (para no compararla consigo misma); use 0 al crear.
    public boolean existeCruce(String fecha, String hora, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM Cita WHERE fecha = ? AND hora = ? "
                + "AND id <> ? AND estado <> 'Cancelada'";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fecha);
            ps.setString(2, hora);
            ps.setInt(3, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al verificar cruce: " + e.getMessage());
            return false;
        }
    }
}