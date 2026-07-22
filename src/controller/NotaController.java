package controller;
import dao.NotaDAO;
import model.Nota;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class NotaController {
    private NotaDAO notaDAO;

    public NotaController() {
        this.notaDAO = new NotaDAO();
    }

    public boolean registrarNota(Nota n) {
        if (n.getAlumno() == null || n.getCurso() == null) return false;
        return notaDAO.insertar(n);
    }

    public boolean actualizarNota(Nota n) { return notaDAO.actualizar(n); }
    public List<Nota> listarTodas()       { return notaDAO.listarTodos(); }

    public List<Nota> listarPorCurso(int idCurso) {
        return notaDAO.listarPorCurso(idCurso);
    }

    public void cargarTabla(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        notaDAO.listarTodos().forEach(n -> modelo.addRow(new Object[]{
            n.getIdNota(),
            n.getAlumno().getCodigoAlumno(),
            n.getAlumno().getNombre() + " " + n.getAlumno().getApellido(),
            n.getCurso().getNombre(),
            n.getPeriodo(),
            n.getNota1(),
            n.getNota2(),
            n.getNota3(),
            String.format("%.2f", n.getNotaFinal()),
            n.estaAprobado() ? "✅ APROBADO" : "❌ DESAPROBADO"
        }));
    }
}