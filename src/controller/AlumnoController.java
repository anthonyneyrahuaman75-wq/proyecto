package controller;
import dao.AlumnoDAO;
import model.Alumno;
import model.enums.EstadoAlumno;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.stream.Collectors;

public class AlumnoController {
    private AlumnoDAO alumnoDAO;

    public AlumnoController() {
        this.alumnoDAO = new AlumnoDAO();
    }

    public boolean registrarAlumno(Alumno a) {
        if (a.getNombre().isBlank() || a.getDni().isBlank() || a.getCodigoAlumno().isBlank())
            return false;
        return alumnoDAO.insertar(a);
    }

    public boolean actualizarAlumno(Alumno a) { return alumnoDAO.actualizar(a); }
    public boolean eliminarAlumno(int id)      { return alumnoDAO.eliminar(id); }
    public Alumno buscarPorCodigo(String cod)  { return alumnoDAO.buscarPorCodigo(cod); }
    public Alumno buscarPorId(int id)          { return alumnoDAO.buscarPorId(id); }
    public List<Alumno> listarTodos()          { return alumnoDAO.listarTodos(); }

    public List<Alumno> filtrarPorEstado(EstadoAlumno estado) {
        return alumnoDAO.listarTodos().stream()
            .filter(a -> a.getEstado() == estado)
            .collect(Collectors.toList());
    }

    public List<Alumno> buscarPorNombre(String texto) {
        String low = texto.toLowerCase();
        return alumnoDAO.listarTodos().stream()
            .filter(a -> a.getNombre().toLowerCase().contains(low)
                      || a.getApellido().toLowerCase().contains(low))
            .collect(Collectors.toList());
    }

    public void cargarTabla(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        alumnoDAO.listarTodos().forEach(a -> modelo.addRow(new Object[]{
            a.getId(),
            a.getCodigoAlumno(),
            a.getNombre() + " " + a.getApellido(),
            a.getDni(),
            a.getEmail(),
            a.getTelefono(),
            a.getFechaIngreso(),
            a.getEstado()
        }));
    }
}