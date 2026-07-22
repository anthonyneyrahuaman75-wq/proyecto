package view.panels;
import controller.CursoController;
import model.Curso;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CursoPanel extends JPanel {
    private CursoController ctrl;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtCodigo, txtNombre, txtCreditos, txtCiclo;
    private int idSeleccionado = -1;

    public CursoPanel() {
        this.ctrl = new CursoController();
        initUI();
        cargarTabla();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel frm = new JPanel(new GridBagLayout());
        frm.setBorder(BorderFactory.createTitledBorder("Datos del Curso"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        txtCodigo   = new JTextField(12);
        txtNombre   = new JTextField(20);
        txtCreditos = new JTextField(5);
        txtCiclo    = new JTextField(5);

        String[] labels = {"Código:","Nombre:","Créditos:","Ciclo:"};
        JTextField[] fields = {txtCodigo, txtNombre, txtCreditos, txtCiclo};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            frm.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            frm.add(fields[i], gbc);
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton btnGuardar  = crearBtn("💾 Guardar",  new Color(40, 167, 69));
        JButton btnEliminar = crearBtn("🗑 Eliminar", new Color(220, 53, 69));
        JButton btnLimpiar  = crearBtn("🔄 Limpiar",  new Color(108, 117, 125));
        btnPanel.add(btnGuardar); btnPanel.add(btnEliminar); btnPanel.add(btnLimpiar);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(frm,      BorderLayout.CENTER);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);

        String[] cols = {"ID","Código","Nombre","Créditos","Ciclo","Docente"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(25);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Listado de Cursos"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, scroll);
        split.setDividerLocation(280);
        add(split, BorderLayout.CENTER);

        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) cargarEnForm();
        });
    }

    private JButton crearBtn(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return btn;
    }

    private void guardar() {
        if (txtNombre.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Complete los campos.");
            return;
        }
        Curso c = new Curso(
            txtCodigo.getText().trim(),
            txtNombre.getText().trim(),
            Integer.parseInt(txtCreditos.getText().trim()),
            Integer.parseInt(txtCiclo.getText().trim())
        );
        if (ctrl.registrarCurso(c)) {
            JOptionPane.showMessageDialog(this, "✅ Curso registrado.");
            limpiar(); cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Error al registrar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (idSeleccionado < 0) return;
        int op = JOptionPane.showConfirmDialog(this, "¿Eliminar curso?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            if (ctrl.eliminarCurso(idSeleccionado)) { limpiar(); cargarTabla(); }
        }
    }

    private void cargarEnForm() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = (int) modelo.getValueAt(fila, 0);
        txtCodigo.setText((String) modelo.getValueAt(fila, 1));
        txtNombre.setText((String) modelo.getValueAt(fila, 2));
        txtCreditos.setText(String.valueOf(modelo.getValueAt(fila, 3)));
        txtCiclo.setText(String.valueOf(modelo.getValueAt(fila, 4)));
    }

    private void limpiar() {
        idSeleccionado = -1;
        txtCodigo.setText(""); txtNombre.setText("");
        txtCreditos.setText(""); txtCiclo.setText("");
        tabla.clearSelection();
    }

    public void cargarTabla() { ctrl.cargarTabla(modelo); }
}