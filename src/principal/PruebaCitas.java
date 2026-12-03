package principal;

import conexion.Conexion;
import dao.CitaDAO;
import modelo.Cita;

public class PruebaCitas {
    public static void main(String[] args) {
        Conexion.crearTablas();
        CitaDAO dao = new CitaDAO();

        // Cita de prueba para la persona con id 1
        dao.insertar(new Cita(1, "2026-11-05", "10:30", "Prueba", "Pendiente"));

        for (Cita c : dao.listar()) {
            System.out.println(c.getId() + " | " + c.getNombrePersona() + " | "
                    + c.getFecha() + " " + c.getHora() + " | "
                    + c.getMotivo() + " | " + c.getEstado());
        }

        // Limpieza: borra la cita de prueba
        for (Cita c : dao.listar()) {
            if ("Prueba".equals(c.getMotivo())) {
                dao.eliminar(c.getId());
            }
        }
        System.out.println("Prueba terminada.");
    }
}