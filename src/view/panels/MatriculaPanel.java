package view.panels;
import controller.AlumnoController;
import controller.MatriculaController;
import dao.CursoDAO;
import model.Alumno;
import model.Curso;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MatriculaPanel extends JPanel {
    private MatriculaController ctrl;
    private AlumnoController    alumnoCtrl;
    private JTextField          txtCodigo, txtPeriodo;
    private JList<Curso>        listCursos;
    private DefaultListModel<Curso> listModel;
    private JTable              tabla;
    private DefaultTableModel   modelo;
    private Alumno              alumnoSeleccionado;

    public MatriculaPanel(MatriculaController ctrl, AlumnoController alumnoCtrl) {
        this.ctrl      = ctrl;
        this.alumnoCtrl = alumnoCtrl;
        initUI();
        cargarTabla();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Formulario
        JPanel frm = new JPanel(new GridLayout(0, 2, 5, 5));
        frm.setBorder(BorderFactory.createTitledBorder("Nueva Matrícula"));
        txtCodigo  = new JTextField();
        txtPeriodo = new JTextField("2024-I");
        JButton btnBuscarAlumno = new JButton(" Buscar Alumno");
        JLabel lblAlumno = new JLabel("— Ninguno seleccionado —");
        frm.add(new JLabel("Código Alumno:")); frm.add(txtCodigo);
        frm.add(btnBuscarAlumno);              frm.add(lblAlumno);
        frm.add(new JLabel("Periodo:"));       frm.add(txtPeriodo);

        // Lista cursos
        listModel = new DefaultListModel<>();
        new CursoDAO().listarTodos().forEach(listModel::addElement);
        listCursos = new JList<>(listModel);
        listCursos.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane scrollCursos = new JScrollPane(listCursos);
        scrollCursos.setBorder(BorderFactory.createTitledBorder("Seleccionar Cursos (Ctrl+Click)"));
        scrollCursos.setPreferredSize(new Dimension(280, 150));

        JButton btnMatricular = new JButton(" Matricular");
        btnMatricular.setBackground(new Color(40, 167, 69));
        btnMatricular.setForeground(Color.WHITE);
        btnMatricular.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnMatricular.setFocusPainted(false);

        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.add(frm,          BorderLayout.NORTH);
        leftPanel.add(scrollCursos, BorderLayout.CENTER);
        leftPanel.add(btnMatricular,BorderLayout.SOUTH);

        // Tabla
        String[] cols = {"ID Matrícula","Cód Alumno","Alumno","Periodo","Fecha","Estado"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(25);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Matrículas Registradas"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, scrollTabla);
        split.setDividerLocation(310);
        add(split, BorderLayout.CENTER);

        // Eventos
        btnBuscarAlumno.addActionListener(e -> {
            alumnoSeleccionado = alumnoCtrl.buscarPorCodigo(txtCodigo.getText().trim());
            lblAlumno.setText(alumnoSeleccionado != null
                ? " " + alumnoSeleccionado.getNombre() + " " + alumnoSeleccionado.getApellido()
                : " No encontrado");
        });

        btnMatricular.addActionListener(e -> {
            if (alumnoSeleccionado == null) {
                JOptionPane.showMessageDialog(this, "Busque un alumno primero.");
                return;
            }
            List<Curso> seleccionados = listCursos.getSelectedValuesList();
            if (seleccionados.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seleccione al menos un curso.");
                return;
            }
            if (ctrl.realizarMatricula(alumnoSeleccionado, new ArrayList<>(seleccionados), txtPeriodo.getText().trim())) {
                JOptionPane.showMessageDialog(this, " Matrícula realizada con éxito.");
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, " Error al matricular.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void cargarTabla() { ctrl.cargarTabla(modelo); }
}