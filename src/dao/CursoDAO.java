package dao;
import model.Curso;
import model.Docente;
import model.enums.TipoContrato;
import model.interfaces.IDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CursoDAO implements IDAO<Curso> {
    private Connection conn;

    public CursoDAO() {
        try { this.conn = Conexion.getInstancia(); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public boolean insertar(Curso c) {
        String sql = "INSERT INTO cursos(codigo,nombre,creditos,ciclo,id_docente) VALUES(?,?,?,?,?)";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setInt(3, c.getCreditos());
            ps.setInt(4, c.getCiclo());
            if (c.getDocente() != null) ps.setInt(5, c.getDocente().getId());
            else ps.setNull(5, Types.INTEGER);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean actualizar(Curso c) {
        String sql = "UPDATE cursos SET codigo=?,nombre=?,creditos=?,ciclo=?,id_docente=? WHERE id_curso=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setInt(3, c.getCreditos());
            ps.setInt(4, c.getCiclo());
            if (c.getDocente() != null) ps.setInt(5, c.getDocente().getId());
            else ps.setNull(5, Types.INTEGER);
            ps.setInt(6, c.getIdCurso());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean eliminar(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM cursos WHERE id_curso=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public Curso buscarPorId(int id) {
        String sql = "SELECT c.*, p.id as pid, p.nombre, p.apellido, p.email, p.telefono, p.dni, " +
                     "d.especialidad, d.tipo_contrato, d.salario_base " +
                     "FROM cursos c LEFT JOIN docentes d ON c.id_docente=d.id " +
                     "LEFT JOIN personas p ON d.id=p.id WHERE c.id_curso=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearCurso(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<Curso> listarTodos() {
        List<Curso> lista = new ArrayList<>();
        String sql = "SELECT c.*, p.id as pid, p.nombre, p.apellido, p.email, p.telefono, p.dni, " +
                     "d.especialidad, d.tipo_contrato, d.salario_base " +
                     "FROM cursos c LEFT JOIN docentes d ON c.id_docente=d.id " +
                     "LEFT JOIN personas p ON d.id=p.id WHERE c.activo=1 ORDER BY c.ciclo,c.codigo";
        try {
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) lista.add(mapearCurso(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    private Curso mapearCurso(ResultSet rs) throws SQLException {
        Docente doc = null;
        if (rs.getObject("pid") != null) {
            doc = new Docente(
                rs.getInt("pid"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("email"),
                rs.getString("telefono"),
                rs.getString("dni"),
                rs.getString("especialidad"),
                TipoContrato.valueOf(rs.getString("tipo_contrato")),
                rs.getDouble("salario_base")
            );
        }
        return new Curso(
            rs.getInt("id_curso"),
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getInt("creditos"),
            rs.getInt("ciclo"),
            doc
        );
    }
}