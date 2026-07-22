package view.panels;
import controller.NotaController;
import controller.AlumnoController;
import controller.CursoController;
import model.Alumno;
import model.Curso;
import model.Nota;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class NotaPanel extends JPanel {
    private NotaController    ctrl;
    private AlumnoController  alumnoCtrl;
    private CursoController   cursoCtrl;
    private JTable            tabla;
    private DefaultTableModel modelo;
    private JTextField        txtCodigo, txtNota1, txtNota2, txtNota3;
    private JComboBox<Curso>  cbCurso;
    private JLabel            lblAlumno, lblPromedio;
    private Alumno            alumnoSeleccionado;

    public NotaPanel() {
        this.ctrl       = new NotaController();
        this.alumnoCtrl = new AlumnoController();
        this.cursoCtrl  = new CursoController();
        initUI();
        cargarTabla();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel frm = new JPanel(new GridBagLayout());
        frm.setBorder(BorderFactory.createTitledBorder("Registro de Notas"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        txtCodigo  = new JTextField(12);
        txtNota1   = new JTextField(6);
        txtNota2   = new JTextField(6);
        txtNota3   = new JTextField(6);
        lblAlumno  = new JLabel("— Ninguno —");
        lblPromedio= new JLabel("Promedio: —");
        lblPromedio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPromedio.setForeground(new Color(0, 123, 255));

        // Combo cursos
        cbCurso = new JComboBox<>();
        cursoCtrl.listarTodos().forEach(c -> cbCurso.addItem(c));

        JButton btnBuscar = new JButton("🔍 Buscar");
        btnBuscar.setBackground(new Color(23, 162, 184));
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setFocusPainted(false);

        // Fila 0
        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0;
        frm.add(new JLabel("Código Alumno:"), gbc);
        gbc.gridx=1; gbc.weightx=1;
        frm.add(txtCodigo, gbc);
        gbc.gridx=2; gbc.weightx=0;
        frm.add(btnBuscar, gbc);

        // Fila 1
        gbc.gridx=0; gbc.gridy=1;
        frm.add(new JLabel("Alumno:"), gbc);
        gbc.gridx=1; gbc.gridwidth=2;
        frm.add(lblAlumno, gbc);
        gbc.gridwidth=1;

        // Fila 2
        gbc.gridx=0; gbc.gridy=2;
        frm.add(new JLabel("Curso:"), gbc);
        gbc.gridx=1; gbc.gridwidth=2;
        frm.add(cbCurso, gbc);
        gbc.gridwidth=1;

        // Filas notas
        String[] notaLabels = {"Nota 1 (30%):", "Nota 2 (30%):", "Nota 3 (40%):"};
        JTextField[] notaFields = {txtNota1, txtNota2, txtNota3};
        for (int i = 0; i < 3; i++) {
            gbc.gridx=0; gbc.gridy=3+i;
            frm.add(new JLabel(notaLabels[i]), gbc);
            gbc.gridx=1; gbc.gridwidth=2;
            frm.add(notaFields[i], gbc);
            gbc.gridwidth=1;
        }

        // Fila promedio
        gbc.gridx=0; gbc.gridy=6;
        frm.add(new JLabel("Resultado:"), gbc);
        gbc.gridx=1; gbc.gridwidth=2;
        frm.add(lblPromedio, gbc);
        gbc.gridwidth=1;

        // Botones
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton btnGuardar   = crearBtn(" Guardar",   new Color(40, 167, 69));
        JButton btnCalcular  = crearBtn(" Calcular",  new Color(255, 153, 0));
        JButton btnLimpiar   = crearBtn(" Limpiar",   new Color(108, 117, 125));
        btnPanel.add(btnGuardar); btnPanel.add(btnCalcular); btnPanel.add(btnLimpiar);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(frm,      BorderLayout.CENTER);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);

        // Tabla
        String[] cols = {"ID","Código","Alumno","Curso","Periodo","N1","N2","N3","Final","Estado"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(25);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Notas Registradas"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, scroll);
        split.setDividerLocation(340);
        add(split, BorderLayout.CENTER);

        // Eventos
        btnBuscar.addActionListener(e -> {
            alumnoSeleccionado = alumnoCtrl.buscarPorCodigo(txtCodigo.getText().trim());
            lblAlumno.setText(alumnoSeleccionado != null
                ? "✅ " + alumnoSeleccionado.getNombre() + " " + alumnoSeleccionado.getApellido()
                : "❌ No encontrado");
        });

        btnCalcular.addActionListener(e -> {
            try {
                double n1 = Double.parseDouble(txtNota1.getText().trim());
                double n2 = Double.parseDouble(txtNota2.getText().trim());
                double n3 = Double.parseDouble(txtNota3.getText().trim());
                double prom = (n1 * 0.3) + (n2 * 0.3) + (n3 * 0.4);
                lblPromedio.setText(String.format("Promedio: %.2f %s", prom,
                    prom >= 10.5 ? " APROBADO" : " DESAPROBADO"));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, " Las notas deben ser números.");
            }
        });

        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiar());
    }

    private JButton crearBtn(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return btn;
    }

    private void guardar() {
        if (alumnoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Busque un alumno primero.");
            return;
        }
        if (cbCurso.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un curso.");
            return;
        }
        try {
            double n1 = Double.parseDouble(txtNota1.getText().trim());
            double n2 = Double.parseDouble(txtNota2.getText().trim());
            double n3 = Double.parseDouble(txtNota3.getText().trim());
            Curso cursoSel = (Curso) cbCurso.getSelectedItem();
            Nota nota = new Nota(alumnoSeleccionado, cursoSel, "2024-I", n1, n2, n3);
            if (ctrl.registrarNota(nota)) {
                JOptionPane.showMessageDialog(this, " Nota registrada correctamente.");
                limpiar(); cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, " Error al registrar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, " Las notas deben ser números.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        alumnoSeleccionado = null;
        txtCodigo.setText(""); txtNota1.setText("");
        txtNota2.setText(""); txtNota3.setText("");
        lblAlumno.setText("— Ninguno —");
        lblPromedio.setText("Promedio: —");
        tabla.clearSelection();
    }

    public void cargarTabla() { ctrl.cargarTabla(modelo); }
}
