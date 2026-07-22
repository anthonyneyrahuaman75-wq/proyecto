package controller;
import dao.CursoDAO;
import model.Curso;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class CursoController {
    private CursoDAO cursoDAO;

    public CursoController() {
        this.cursoDAO = new CursoDAO();
    }

    public boolean registrarCurso(Curso c) {
        if (c.getNombre().isBlank() || c.getCodigo().isBlank()) return false;
        return cursoDAO.insertar(c);
    }

    public boolean actualizarCurso(Curso c) { return cursoDAO.actualizar(c); }
    public boolean eliminarCurso(int id)    { return cursoDAO.eliminar(id); }
    public Curso buscarPorId(int id)        { return cursoDAO.buscarPorId(id); }
    public List<Curso> listarTodos()        { return cursoDAO.listarTodos(); }

    public void cargarTabla(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        cursoDAO.listarTodos().forEach(c -> modelo.addRow(new Object[]{
            c.getIdCurso(),
            c.getCodigo(),
            c.getNombre(),
            c.getCreditos(),
            c.getCiclo(),
            c.getDocente() != null
                ? c.getDocente().getNombre() + " " + c.getDocente().getApellido()
                : "Sin asignar"
        }));
    }
}