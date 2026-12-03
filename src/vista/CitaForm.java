package vista;

import dao.CitaDAO;
import dao.PersonaDAO;
import modelo.Cita;
import modelo.Persona;
import reporte.ReporteCitasPDF;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.GridBagLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class CitaForm extends JFrame {

    private final CitaDAO citaDAO = new CitaDAO();
    private final PersonaDAO personaDAO = new PersonaDAO();

    private JTextField txtId, txtFecha, txtHora, txtMotivo;
    private JComboBox<PersonaItem> cmbPersona;
    private JComboBox<String> cmbEstado;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    // Misma lista que se ve en la tabla (misma posición = misma fila)
    private List<Cita> citasEnTabla = new ArrayList<>();

    // Elemento de la lista desplegable: guarda el id y muestra el nombre
    private static class PersonaItem {
        final int id;
        final String nombre;

        PersonaItem(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return id + " - " + nombre;
        }
    }

    public CitaForm() {
        setTitle("Gestión de Citas");
        setSize(1000, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel cuerpo = Estilo.preparar(this, "Gestión de Citas",
                "Agende, modifique y exporte las citas de sus clientes");
        cuerpo.add(crearTarjetaFormulario(), BorderLayout.NORTH);
        cuerpo.add(crearTarjetaTabla(), BorderLayout.CENTER);

        recargarPersonas();
        cargarTabla();
    }

    // ---------- Formulario y botones ----------
    private JPanel crearTarjetaFormulario() {
        JPanel tarjeta = Estilo.tarjeta("Datos de la cita");

        txtId = new JTextField();
        cmbPersona = new JComboBox<>();
        txtFecha = new JTextField(LocalDate.now().toString());
        txtHora = new JTextField("09:00");
        txtMotivo = new JTextField();
        cmbEstado = new JComboBox<>(new String[]{
            "Pendiente", "Confirmada", "Completada", "Cancelada"});

        Estilo.campoLectura(txtId);
        Estilo.combo(cmbPersona);
        Estilo.campo(txtFecha);
        Estilo.campo(txtHora);
        Estilo.campo(txtMotivo);
        Estilo.combo(cmbEstado);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        Estilo.fila(campos, 0, 0, "ID:", txtId);
        Estilo.fila(campos, 0, 1, "Persona:", cmbPersona);
        Estilo.fila(campos, 1, 0, "Fecha (AAAA-MM-DD):", txtFecha);
        Estilo.fila(campos, 1, 1, "Hora (HH:mm):", txtHora);
        Estilo.fila(campos, 2, 0, "Motivo:", txtMotivo);
        Estilo.fila(campos, 2, 1, "Estado:", cmbEstado);

        JButton btnGuardar = Estilo.boton("Guardar", Estilo.VERDE);
        JButton btnActualizar = Estilo.boton("Actualizar", Estilo.AZUL);
        JButton btnEliminar = Estilo.boton("Eliminar", Estilo.ROJO);
        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.GRIS_BOTON);
        JButton btnPdf = Estilo.boton("Exportar PDF", Estilo.NARANJA);

        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnPdf.addActionListener(e -> exportarPdf());

        tarjeta.add(campos, BorderLayout.CENTER);
        tarjeta.add(Estilo.panelBotones(btnGuardar, btnActualizar, btnEliminar,
                btnLimpiar, btnPdf), BorderLayout.SOUTH);
        return tarjeta;
    }

    // ---------- Tabla ----------
    private JPanel crearTarjetaTabla() {
        JPanel tarjeta = Estilo.tarjeta("Listado de citas");

        modeloTabla = new DefaultTableModel(
                new String[]{"ID", "Persona", "Fecha", "Hora", "Motivo", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.getColumnModel().getColumn(0).setMaxWidth(70);
        tabla.getColumnModel().getColumn(2).setMaxWidth(120);
        tabla.getColumnModel().getColumn(3).setMaxWidth(80);
        tabla.getColumnModel().getColumn(5).setMaxWidth(130);
        Estilo.columnaEstado(tabla, 5);

        // Al hacer clic en una fila, se llenan los campos
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int f = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && f >= 0 && f < citasEnTabla.size()) {
                Cita c = citasEnTabla.get(f);
                txtId.setText(String.valueOf(c.getId()));
                seleccionarPersona(c.getPersonaId());
                txtFecha.setText(c.getFecha());
                txtHora.setText(c.getHora());
                txtMotivo.setText(c.getMotivo() == null ? "" : c.getMotivo());
                cmbEstado.setSelectedItem(c.getEstado());
            }
        });

        tarjeta.add(Estilo.tabla(tabla), BorderLayout.CENTER);
        return tarjeta;
    }

    // ---------- Carga de datos ----------
    // Es public para que el menú la pueda llamar al abrir la ventana
    public void recargarPersonas() {
        PersonaItem anterior = (PersonaItem) cmbPersona.getSelectedItem();
        cmbPersona.removeAllItems();
        for (Persona p : personaDAO.listar()) {
            cmbPersona.addItem(new PersonaItem(p.getId(), p.getNombres()));
        }
        if (anterior != null) {
            seleccionarPersona(anterior.id);
        }
    }

    private void seleccionarPersona(int personaId) {
        for (int i = 0; i < cmbPersona.getItemCount(); i++) {
            if (cmbPersona.getItemAt(i).id == personaId) {
                cmbPersona.setSelectedIndex(i);
                return;
            }
        }
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        citasEnTabla = citaDAO.listar();
        for (Cita c : citasEnTabla) {
            modeloTabla.addRow(new Object[]{
                c.getId(), c.getNombrePersona(), c.getFecha(),
                c.getHora(), c.getMotivo(), c.getEstado()});
        }
    }

    // ---------- Validación ----------
    // Lee el formulario y devuelve una Cita, o null si hay algún error
    private Cita leerFormulario(int id) {
        PersonaItem persona = (PersonaItem) cmbPersona.getSelectedItem();
        if (persona == null) {
            aviso("Primero debe registrar al menos una persona.");
            return null;
        }

        String fecha;
        try {
            fecha = LocalDate.parse(txtFecha.getText().trim()).toString();
        } catch (DateTimeParseException ex) {
            aviso("Fecha inválida. Use el formato AAAA-MM-DD, por ejemplo 2026-11-05.");
            return null;
        }

        String hora;
        try {
            LocalTime t = LocalTime.parse(txtHora.getText().trim(),
                    DateTimeFormatter.ofPattern("H:mm"));
            hora = t.format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException ex) {
            aviso("Hora inválida. Use el formato HH:mm, por ejemplo 14:30.");
            return null;
        }

        String motivo = txtMotivo.getText().trim();
        if (motivo.isEmpty()) {
            aviso("Escriba el motivo de la cita.");
            return null;
        }

        String estado = (String) cmbEstado.getSelectedItem();
        return new Cita(id, persona.id, fecha, hora, motivo, estado);
    }

    private boolean hayCruce(Cita c) {
        if ("Cancelada".equals(c.getEstado())) {
            return false;
        }
        if (citaDAO.existeCruce(c.getFecha(), c.getHora(), c.getId())) {
            aviso("Ya existe una cita para el " + c.getFecha()
                    + " a las " + c.getHora() + ".\nElija otra fecha u hora.");
            return true;
        }
        return false;
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atención",
                JOptionPane.WARNING_MESSAGE);
    }

    // ---------- Operaciones ----------
    private void guardar() {
        Cita c = leerFormulario(0);
        if (c == null || hayCruce(c)) return;

        if (citaDAO.insertar(c)) {
            JOptionPane.showMessageDialog(this, "Cita guardada correctamente.");
            limpiar();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo guardar la cita.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (txtId.getText().isEmpty()) {
            aviso("Seleccione una cita de la tabla.");
            return;
        }
        Cita c = leerFormulario(Integer.parseInt(txtId.getText()));
        if (c == null || hayCruce(c)) return;

        if (citaDAO.actualizar(c)) {
            JOptionPane.showMessageDialog(this, "Cita actualizada correctamente.");
            limpiar();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo actualizar la cita.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (txtId.getText().isEmpty()) {
            aviso("Seleccione una cita de la tabla.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar esta cita?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            if (citaDAO.eliminar(Integer.parseInt(txtId.getText()))) {
                JOptionPane.showMessageDialog(this, "Cita eliminada.");
                limpiar();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar la cita.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtFecha.setText(LocalDate.now().toString());
        txtHora.setText("09:00");
        txtMotivo.setText("");
        cmbEstado.setSelectedIndex(0);
        tabla.clearSelection();
    }

    // ---------- Exportar a PDF ----------
    private void exportarPdf() {
        String[] opciones = {"Todas", "Pendiente", "Confirmada", "Completada", "Cancelada"};
        String filtro = (String) JOptionPane.showInputDialog(this,
                "¿Qué citas desea exportar?", "Exportar a PDF",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (filtro == null) {
            return;
        }

        List<Cita> lista = new ArrayList<>();
        for (Cita c : citaDAO.listar()) {
            if ("Todas".equals(filtro) || filtro.equals(c.getEstado())) {
                lista.add(c);
            }
        }
        if (lista.isEmpty()) {
            aviso("No hay citas para exportar con ese filtro.");
            return;
        }

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte de citas");
        selector.setSelectedFile(new File("Citas_" + LocalDate.now() + ".pdf"));
        selector.setFileFilter(new FileNameExtensionFilter("Archivo PDF (*.pdf)", "pdf"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".pdf");
        }
        if (archivo.exists()) {
            int sobre = JOptionPane.showConfirmDialog(this,
                    "El archivo ya existe. ¿Desea reemplazarlo?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (sobre != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            ReporteCitasPDF.generar(lista, archivo, filtro);

            int abrir = JOptionPane.showConfirmDialog(this,
                    "PDF guardado en:\n" + archivo.getAbsolutePath()
                    + "\n\n¿Desea abrirlo ahora?",
                    "PDF generado", JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);
            if (abrir == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(archivo);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo generar el PDF:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}