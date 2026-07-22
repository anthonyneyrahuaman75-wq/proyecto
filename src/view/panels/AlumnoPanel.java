package view.panels;
import controller.AlumnoController;
import model.Alumno;
import model.enums.EstadoAlumno;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AlumnoPanel extends JPanel {
    private AlumnoController ctrl;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtNombre, txtApellido, txtEmail, txtTelefono, txtDni, txtCodigo;
    private JComboBox<EstadoAlumno> cbEstado;
    private JButton btnGuardar, btnActualizar, btnEliminar, btnLimpiar, btnBuscar;
    private int idSeleccionado = -1;

    public AlumnoPanel(AlumnoController ctrl) {
        this.ctrl = ctrl;
        initUI();
        cargarTabla();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel frmPanel = new JPanel(new GridBagLayout());
        frmPanel.setBorder(BorderFactory.createTitledBorder("Datos del Alumno"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        txtNombre   = new JTextField(15);
        txtApellido = new JTextField(15);
        txtEmail    = new JTextField(20);
        txtTelefono = new JTextField(12);
        txtDni      = new JTextField(10);
        txtCodigo   = new JTextField(12);
        cbEstado    = new JComboBox<>(EstadoAlumno.values());

        String[] labels = {"Nombre:","Apellido:","Email:","Teléfono:","DNI:","Código:","Estado:"};
        JComponent[] fields = {txtNombre, txtApellido, txtEmail, txtTelefono, txtDni, txtCodigo, cbEstado};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            frmPanel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            frmPanel.add(fields[i], gbc);
        }

        // Botones en 2 filas
        JPanel btnPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        btnGuardar    = crearBtn(" Guardar",   new Color(40, 167, 69));
        btnActualizar = crearBtn(" Actualizar", new Color(0, 123, 255));
        btnEliminar   = crearBtn(" Eliminar",   new Color(220, 53, 69));
        btnLimpiar    = crearBtn(" Limpiar",    new Color(108, 117, 125));
        btnBuscar     = crearBtn(" Buscar",     new Color(23, 162, 184));
        btnPanel.add(btnGuardar);
        btnPanel.add(btnActualizar);
        btnPanel.add(btnEliminar);
        btnPanel.add(btnLimpiar);
        btnPanel.add(btnBuscar);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(frmPanel, BorderLayout.CENTER);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);

        String[] cols = {"ID","Código","Nombre Completo","DNI","Email","Teléfono","Fecha Ingreso","Estado"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de Alumnos"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, scroll);
        split.setDividerLocation(320);
        add(split, BorderLayout.CENTER);

        btnGuardar.addActionListener(e    -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e   -> eliminar());
        btnLimpiar.addActionListener(e    -> limpiar());
        btnBuscar.addActionListener(e     -> buscar());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1)
                cargarEnForm();
        });
    }

    private JButton crearBtn(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return btn;
    }

    private void guardar() {
        if (txtNombre.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Complete los campos obligatorios.");
            return;
        }
        Alumno a = new Alumno(
            txtNombre.getText().trim(),
            txtApellido.getText().trim(),
            txtEmail.getText().trim(),
            txtDni.getText().trim(),
            txtCodigo.getText().trim()
        );
        a.setTelefono(txtTelefono.getText().trim());
        a.setEstado((EstadoAlumno) cbEstado.getSelectedItem());
        if (ctrl.registrarAlumno(a)) {
            JOptionPane.showMessageDialog(this, " Alumno registrado correctamente.");
            limpiar(); cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, " Error al registrar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (idSeleccionado < 0) return;
        Alumno a = ctrl.buscarPorId(idSeleccionado);
        if (a == null) return;
        a.setNombre(txtNombre.getText().trim());
        a.setApellido(txtApellido.getText().trim());
        a.setEmail(txtEmail.getText().trim());
        a.setTelefono(txtTelefono.getText().trim());
        a.setDni(txtDni.getText().trim());
        a.setCodigoAlumno(txtCodigo.getText().trim());
        a.setEstado((EstadoAlumno) cbEstado.getSelectedItem());
        if (ctrl.actualizarAlumno(a)) {
            JOptionPane.showMessageDialog(this, " Actualizado.");
            limpiar(); cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, " Error al actualizar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) return;
        int op = JOptionPane.showConfirmDialog(this, "¿Eliminar alumno?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            if (ctrl.eliminarAlumno(idSeleccionado)) { limpiar(); cargarTabla(); }
        }
    }

    private void buscar() {
        String txt = JOptionPane.showInputDialog(this, "Ingrese nombre o apellido:");
        if (txt == null || txt.isBlank()) { cargarTabla(); return; }
        modelo.setRowCount(0);
        ctrl.buscarPorNombre(txt).forEach(a -> modelo.addRow(new Object[]{
            a.getId(), a.getCodigoAlumno(),
            a.getNombre() + " " + a.getApellido(),
            a.getDni(), a.getEmail(),
            a.getTelefono(),
            a.getFechaIngreso(), a.getEstado()
        }));
    }

    private void cargarEnForm() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = (int) modelo.getValueAt(fila, 0);
        txtCodigo.setText((String) modelo.getValueAt(fila, 1));
        String[] partes = ((String) modelo.getValueAt(fila, 2)).split(" ", 2);
        txtNombre.setText(partes[0]);
        txtApellido.setText(partes.length > 1 ? partes[1] : "");
        txtDni.setText((String) modelo.getValueAt(fila, 3));
        txtEmail.setText((String) modelo.getValueAt(fila, 4));
        txtTelefono.setText(modelo.getValueAt(fila, 5) != null
            ? modelo.getValueAt(fila, 5).toString() : "");
        cbEstado.setSelectedItem(modelo.getValueAt(fila, 7));
    }

    private void limpiar() {
        idSeleccionado = -1;
        txtNombre.setText(""); txtApellido.setText(""); txtEmail.setText("");
        txtTelefono.setText(""); txtDni.setText(""); txtCodigo.setText("");
        cbEstado.setSelectedIndex(0); tabla.clearSelection();
    }

    public void cargarTabla() { ctrl.cargarTabla(modelo); }
}