package view.panels;
import controller.DocenteController;
import model.Docente;
import model.enums.TipoContrato;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DocentePanel extends JPanel {
    private DocenteController ctrl;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtNombre, txtApellido, txtEmail, txtTelefono, txtDni, txtEspecialidad, txtSalario;
    private JComboBox<TipoContrato> cbContrato;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private int idSeleccionado = -1;

    public DocentePanel() {
        this.ctrl = new DocenteController();
        initUI();
        cargarTabla();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel frm = new JPanel(new GridBagLayout());
        frm.setBorder(BorderFactory.createTitledBorder("Datos del Docente"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        txtNombre       = new JTextField(15);
        txtApellido     = new JTextField(15);
        txtEmail        = new JTextField(20);
        txtTelefono     = new JTextField(12);
        txtDni          = new JTextField(10);
        txtEspecialidad = new JTextField(20);
        txtSalario      = new JTextField(10);
        cbContrato      = new JComboBox<>(TipoContrato.values());

        String[] labels = {"Nombre:","Apellido:","Email:","Teléfono:",
                           "DNI:","Especialidad:","Salario Base:","Contrato:"};
        JComponent[] fields = {txtNombre, txtApellido, txtEmail, txtTelefono,
                                txtDni, txtEspecialidad, txtSalario, cbContrato};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            frm.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            frm.add(fields[i], gbc);
        }

        // Botones en 2 filas
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        btnGuardar    = crearBtn(" Guardar",    new Color(40, 167, 69));
        btnActualizar = crearBtn(" Actualizar",  new Color(0, 123, 255));
        btnEliminar   = crearBtn(" Eliminar",    new Color(220, 53, 69));
        btnLimpiar    = crearBtn(" Limpiar",     new Color(108, 117, 125));
        btnPanel.add(btnGuardar);
        btnPanel.add(btnActualizar);
        btnPanel.add(btnEliminar);
        btnPanel.add(btnLimpiar);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(frm,      BorderLayout.CENTER);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);

        String[] cols = {"ID","Nombre Completo","DNI","Email","Especialidad","Contrato","Pago Total"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(25);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de Docentes"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, scroll);
        split.setDividerLocation(320);
        add(split, BorderLayout.CENTER);

        btnGuardar.addActionListener(e    -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e   -> eliminar());
        btnLimpiar.addActionListener(e    -> limpiar());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1)
                cargarEnForm();
        });
    }

    private JButton crearBtn(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return btn;
    }

    private void guardar() {
        if (txtNombre.getText().isBlank() || txtDni.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Complete los campos obligatorios.");
            return;
        }
        try {
            Docente d = new Docente(
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                txtEmail.getText().trim(),
                txtDni.getText().trim(),
                txtEspecialidad.getText().trim(),
                (TipoContrato) cbContrato.getSelectedItem(),
                Double.parseDouble(txtSalario.getText().trim())
            );
            d.setTelefono(txtTelefono.getText().trim());
            if (ctrl.registrarDocente(d)) {
                JOptionPane.showMessageDialog(this, " Docente registrado.");
                limpiar(); cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, " Error al registrar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, " Salario debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (idSeleccionado < 0) return;
        Docente d = ctrl.buscarPorId(idSeleccionado);
        if (d == null) return;
        try {
            d.setNombre(txtNombre.getText().trim());
            d.setApellido(txtApellido.getText().trim());
            d.setEmail(txtEmail.getText().trim());
            d.setTelefono(txtTelefono.getText().trim());
            d.setDni(txtDni.getText().trim());
            d.setEspecialidad(txtEspecialidad.getText().trim());
            d.setTipoContrato((TipoContrato) cbContrato.getSelectedItem());
            d.setSalarioBase(Double.parseDouble(txtSalario.getText().trim()));
            if (ctrl.actualizarDocente(d)) {
                JOptionPane.showMessageDialog(this, " Actualizado.");
                limpiar(); cargarTabla();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, " Salario debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) return;
        int op = JOptionPane.showConfirmDialog(this, "¿Eliminar docente?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            if (ctrl.eliminarDocente(idSeleccionado)) {
                JOptionPane.showMessageDialog(this, " Eliminado.");
                limpiar(); cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, " Error al eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarEnForm() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = (int) modelo.getValueAt(fila, 0);
        Docente d = ctrl.buscarPorId(idSeleccionado);
        if (d == null) return;
        txtNombre.setText(d.getNombre());
        txtApellido.setText(d.getApellido());
        txtEmail.setText(d.getEmail() != null ? d.getEmail() : "");
        txtTelefono.setText(d.getTelefono() != null ? d.getTelefono() : "");
        txtDni.setText(d.getDni());
        txtEspecialidad.setText(d.getEspecialidad() != null ? d.getEspecialidad() : "");
        txtSalario.setText(String.valueOf(d.getSalarioBase()));
        cbContrato.setSelectedItem(d.getTipoContrato());
    }

    private void limpiar() {
        idSeleccionado = -1;
        txtNombre.setText(""); txtApellido.setText(""); txtEmail.setText("");
        txtTelefono.setText(""); txtDni.setText(""); txtEspecialidad.setText("");
        txtSalario.setText(""); cbContrato.setSelectedIndex(0);
        tabla.clearSelection();
    }

    public void cargarTabla() { ctrl.cargarTabla(modelo); }
}