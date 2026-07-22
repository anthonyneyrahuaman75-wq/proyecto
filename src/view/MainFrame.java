package view;
import controller.AlumnoController;
import controller.MatriculaController;
import view.panels.AlumnoPanel;
import view.panels.MatriculaPanel;
import view.panels.CursoPanel;
import view.panels.DocentePanel;
import view.panels.NotaPanel;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private AlumnoController    alumnoCtrl;
    private MatriculaController matriculaCtrl;

    public MainFrame() {
        alumnoCtrl    = new AlumnoController();
        matriculaCtrl = new MatriculaController();
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistema de Matrícula Académica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Barra de menú
        JMenuBar menuBar = new JMenuBar();
        JMenu mArchivo   = new JMenu("Archivo");
        JMenuItem miSalir = new JMenuItem("Salir");
        miSalir.addActionListener(e -> System.exit(0));
        mArchivo.add(miSalir);
        menuBar.add(mArchivo);
        setJMenuBar(menuBar);

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(33, 53, 85));
        header.setPreferredSize(new Dimension(0, 60));
        JLabel titulo = new JLabel("Sistema de Matrícula Académica");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        header.add(titulo);
        add(header, BorderLayout.NORTH);

        // Pestañas
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.addTab(" Alumnos",   new AlumnoPanel(alumnoCtrl));
        tabbedPane.addTab(" Matrícula", new MatriculaPanel(matriculaCtrl, alumnoCtrl));
        tabbedPane.addTab(" Cursos",    new CursoPanel());
        tabbedPane.addTab(" Docentes",  new DocentePanel());
        tabbedPane.addTab(" Notas",     new NotaPanel());
        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }
}