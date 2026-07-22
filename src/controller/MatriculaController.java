package controller;
import dao.MatriculaDAO;
import model.Alumno;
import model.Curso;
import model.Matricula;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.stream.Collectors;

public class MatriculaController {
    private MatriculaDAO matriculaDAO;

    public MatriculaController() {
        this.matriculaDAO = new MatriculaDAO();
    }

    public boolean realizarMatricula(Alumno alumno, List<Curso> cursos, String periodo) {
        if (alumno == null || cursos.isEmpty() || periodo.isBlank()) return false;
        Matricula m = new Matricula(alumno, periodo);
        cursos.forEach(m::agregarCurso);
        return matriculaDAO.insertar(m);
    }

    public List<Matricula> listarTodas() { return matriculaDAO.listarTodos(); }

    public List<Matricula> listarPorAlumno(int idAlumno) {
        return matriculaDAO.listarPorAlumno(idAlumno);
    }

    // Lambda - filtrar por periodo
    public List<Matricula> filtrarPorPeriodo(String periodo) {
        return matriculaDAO.listarTodos().stream()
            .filter(m -> m.getPeriodo().equals(periodo))
            .collect(Collectors.toList());
    }

    public void cargarTabla(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        matriculaDAO.listarTodos().forEach(m -> modelo.addRow(new Object[]{
            m.getIdMatricula(),
            m.getAlumno().getCodigoAlumno(),
            m.getAlumno().getNombre() + " " + m.getAlumno().getApellido(),
            m.getPeriodo(),
            m.getFecha(),
            m.getEstado()
        }));
    }
}