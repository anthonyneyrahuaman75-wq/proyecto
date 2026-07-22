package dao;
import model.Alumno;
import model.Curso;
import model.Matricula;
import model.enums.EstadoMatricula;
import model.interfaces.IDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatriculaDAO implements IDAO<Matricula> {
    private Connection conn;

    public MatriculaDAO() {
        try { this.conn = Conexion.getInstancia(); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public boolean insertar(Matricula m) {
        String sqlM = "INSERT INTO matriculas(id_alumno,fecha,periodo,estado) VALUES(?,?,?,?)";
        String sqlD = "INSERT INTO detalle_matricula(id_matricula,id_curso) VALUES(?,?)";
        try {
            conn.setAutoCommit(false);
            PreparedStatement ps = conn.prepareStatement(sqlM, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, m.getAlumno().getId());
            ps.setDate(2, Date.valueOf(m.getFecha()));
            ps.setString(3, m.getPeriodo());
            ps.setString(4, m.getEstado().name());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int idMat = rs.getInt(1);
                m.setIdMatricula(idMat);
                PreparedStatement ps2 = conn.prepareStatement(sqlD);
                for (Curso c : m.getCursos()) {
                    ps2.setInt(1, idMat);
                    ps2.setInt(2, c.getIdCurso());
                    ps2.addBatch();
                }
                ps2.executeBatch();
            }
            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); }
            catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean actualizar(Matricula m) { return false; }

    @Override
    public boolean eliminar(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM matriculas WHERE id_matricula=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public Matricula buscarPorId(int id) { return null; }

    @Override
    public List<Matricula> listarTodos() {
        List<Matricula> lista = new ArrayList<>();
        String sql = "SELECT m.*, p.nombre, p.apellido, a.codigo_alumno " +
                     "FROM matriculas m JOIN alumnos a ON m.id_alumno=a.id " +
                     "JOIN personas p ON a.id=p.id ORDER BY m.fecha DESC";
        try {
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                Alumno al = new Alumno();
                al.setId(rs.getInt("id_alumno"));
                al.setNombre(rs.getString("nombre"));
                al.setApellido(rs.getString("apellido"));
                al.setCodigoAlumno(rs.getString("codigo_alumno"));
                Matricula mat = new Matricula(al, rs.getString("periodo"));
                mat.setIdMatricula(rs.getInt("id_matricula"));
                mat.setFecha(rs.getDate("fecha").toLocalDate());
                mat.setEstado(EstadoMatricula.valueOf(rs.getString("estado")));
                lista.add(mat);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public List<Matricula> listarPorAlumno(int idAlumno) {
        List<Matricula> lista = new ArrayList<>();
        String sql = "SELECT * FROM matriculas WHERE id_alumno=? ORDER BY fecha DESC";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idAlumno);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Matricula m = new Matricula();
                m.setIdMatricula(rs.getInt("id_matricula"));
                m.setPeriodo(rs.getString("periodo"));
                m.setFecha(rs.getDate("fecha").toLocalDate());
                m.setEstado(EstadoMatricula.valueOf(rs.getString("estado")));
                lista.add(m);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
}