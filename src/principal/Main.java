package principal;

import conexion.Conexion;
import vista.Estilo;
import vista.LoginForm;

public class Main {
    public static void main(String[] args) {
        Estilo.aplicarGlobal();
        Conexion.crearTablas();
        java.awt.EventQueue.invokeLater(() -> new LoginForm().setVisible(true));
    }
}