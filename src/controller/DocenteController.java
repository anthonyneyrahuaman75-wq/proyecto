package controller;
import dao.DocenteDAO;
import model.Docente;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class DocenteController {
    private DocenteDAO docenteDAO;

    public DocenteController() {
        this.docenteDAO = new DocenteDAO();
    }

    public boolean registrarDocente(Docente d) {
        if (d.getNombre().isBlank() || d.getDni().isBlank()) return false;
        return docenteDAO.insertar(d);
    }

    public boolean actualizarDocente(Docente d) { return docenteDAO.actualizar(d); }
    public boolean eliminarDocente(int id)      { return docenteDAO.eliminar(id); }
    public Docente buscarPorId(int id)          { return docenteDAO.buscarPorId(id); }
    public List<Docente> listarTodos()          { return docenteDAO.listarTodos(); }

    public void cargarTabla(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        docenteDAO.listarTodos().forEach(d -> modelo.addRow(new Object[]{
            d.getId(),
            d.getNombre() + " " + d.getApellido(),
            d.getDni(),
            d.getEmail(),
            d.getEspecialidad(),
            d.getTipoContrato(),
            String.format("S/%.2f", d.calcularPago())
        }));
    }
}