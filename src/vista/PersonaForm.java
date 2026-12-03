package vista;

import dao.PersonaDAO;
import modelo.Persona;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PersonaForm extends JFrame {

    private final PersonaDAO dao = new PersonaDAO();

    private JTextField txtId, txtNombres, txtCorreo, txtTelefono;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    public PersonaForm() {
        setTitle("Gestión de Personas (Clientes)");
        setSize(920, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel cuerpo = Estilo.preparar(this, "Gestión de Personas",
                "Registre, edite y elimine a sus clientes");
        cuerpo.add(crearTarjetaFormulario(), BorderLayout.NORTH);
        cuerpo.add(crearTarjetaTabla(), BorderLayout.CENTER);

        cargarTabla();
    }

    // ---------- Formulario y botones ----------
    private JPanel crearTarjetaFormulario() {
        JPanel tarjeta = Estilo.tarjeta("Datos de la persona");

        txtId = new JTextField();
        txtNombres = new JTextField();
        txtCorreo = new JTextField();
        txtTelefono = new JTextField();
        Estilo.campoLectura(txtId);          // el id lo genera la base de datos
        Estilo.campo(txtNombres);
        Estilo.campo(txtCorreo);
        Estilo.campo(txtTelefono);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        Estilo.fila(campos, 0, 0, "ID:", txtId);
        Estilo.fila(campos, 0, 1, "Nombres:", txtNombres);
        Estilo.fila(campos, 1, 0, "Correo:", txtCorreo);
        Estilo.fila(campos, 1, 1, "Teléfono:", txtTelefono);

        JButton btnGuardar = Estilo.boton("Guardar", Estilo.VERDE);
        JButton btnActualizar = Estilo.boton("Actualizar", Estilo.AZUL);
        JButton btnEliminar = Estilo.boton("Eliminar", Estilo.ROJO);
        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.GRIS_BOTON);

        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        tarjeta.add(campos, BorderLayout.CENTER);
        tarjeta.add(Estilo.panelBotones(btnGuardar, btnActualizar, btnEliminar, btnLimpiar),
                BorderLayout.SOUTH);
        return tarjeta;
    }

    // ---------- Tabla ----------
    private JPanel crearTarjetaTabla() {
        JPanel tarjeta = Estilo.tarjeta("Listado de personas");

        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Nombres", "Correo", "Teléfono"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.getColumnModel().getColumn(0).setMaxWidth(70);

        // Al hacer clic en una fila, se llenan los campos
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int f = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && f >= 0) {
                txtId.setText(modeloTabla.getValueAt(f, 0).toString());
                txtNombres.setText(String.valueOf(modeloTabla.getValueAt(f, 1)));
                txtCorreo.setText(String.valueOf(modeloTabla.getValueAt(f, 2)));
                txtTelefono.setText(String.valueOf(modeloTabla.getValueAt(f, 3)));
            }
        });

        tarjeta.add(Estilo.tabla(tabla), BorderLayout.CENTER);
        return tarjeta;
    }

    // ---------- Operaciones ----------
    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        for (Persona p : dao.listar()) {
            modeloTabla.addRow(new Object[]{
                p.getId(), p.getNombres(), p.getCorreo(), p.getTelefono()});
        }
    }

    private boolean validarCampos() {
        if (txtNombres.getText().trim().isEmpty()
                || txtCorreo.getText().trim().isEmpty()
                || txtTelefono.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos.",
                    "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void guardar() {
        if (!validarCampos()) return;
        Persona p = new Persona(txtNombres.getText().trim(),
                txtCorreo.getText().trim(), txtTelefono.getText().trim());
        if (dao.insertar(p)) {
            JOptionPane.showMessageDialog(this, "Persona guardada correctamente.");
            limpiar();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo guardar.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione una persona de la tabla.");
            return;
        }
        if (!validarCampos()) return;
        Persona p = new Persona(Integer.parseInt(txtId.getText()),
                txtNombres.getText().trim(), txtCorreo.getText().trim(),
                txtTelefono.getText().trim());
        if (dao.actualizar(p)) {
            JOptionPane.showMessageDialog(this, "Persona actualizada correctamente.");
            limpiar();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo actualizar.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione una persona de la tabla.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar a esta persona?\n"
                + "(También se borrarán sus citas)",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            if (dao.eliminar(Integer.parseInt(txtId.getText()))) {
                JOptionPane.showMessageDialog(this, "Persona eliminada.");
                limpiar();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtNombres.setText("");
        txtCorreo.setText("");
        txtTelefono.setText("");
        tabla.clearSelection();
    }
}