package dao;
import model.Alumno;
import model.Curso;
import model.Nota;
import model.interfaces.IDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotaDAO implements IDAO<Nota> {
    private Connection conn;

    public NotaDAO() {
        try { this.conn = Conexion.getInstancia(); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public boolean insertar(Nota n) {
        String sql = "INSERT INTO notas(id_alumno,id_curso,periodo,nota1,nota2,nota3,nota_final) VALUES(?,?,?,?,?,?,?)";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, n.getAlumno().getId());
            ps.setInt(2, n.getCurso().getIdCurso());
            ps.setString(3, n.getPeriodo());
            ps.setDouble(4, n.getNota1());
            ps.setDouble(5, n.getNota2());
            ps.setDouble(6, n.getNota3());
            ps.setDouble(7, n.getNotaFinal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean actualizar(Nota n) {
        String sql = "UPDATE notas SET nota1=?,nota2=?,nota3=?,nota_final=? WHERE id_nota=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, n.getNota1());
            ps.setDouble(2, n.getNota2());
            ps.setDouble(3, n.getNota3());
            ps.setDouble(4, n.getNotaFinal());
            ps.setInt(5, n.getIdNota());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override public boolean eliminar(int id) { return false; }
    @Override public Nota buscarPorId(int id)  { return null; }

    @Override
    public List<Nota> listarTodos() { return listarPorCurso(-1); }

    public List<Nota> listarPorCurso(int idCurso) {
        List<Nota> lista = new ArrayList<>();
        String sql = idCurso == -1
            ? "SELECT n.*,pa.nombre as anombre,pa.apellido as aapellido," +
              "al.codigo_alumno,c.nombre as cnombre,c.codigo as ccodigo " +
              "FROM notas n JOIN alumnos al ON n.id_alumno=al.id " +
              "JOIN personas pa ON al.id=pa.id JOIN cursos c ON n.id_curso=c.id_curso"
            : "SELECT n.*,pa.nombre as anombre,pa.apellido as aapellido," +
              "al.codigo_alumno,c.nombre as cnombre,c.codigo as ccodigo " +
              "FROM notas n JOIN alumnos al ON n.id_alumno=al.id " +
              "JOIN personas pa ON al.id=pa.id JOIN cursos c ON n.id_curso=c.id_curso " +
              "WHERE n.id_curso=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            if (idCurso != -1) ps.setInt(1, idCurso);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Alumno a = new Alumno();
                a.setId(rs.getInt("id_alumno"));
                a.setNombre(rs.getString("anombre"));
                a.setApellido(rs.getString("aapellido"));
                a.setCodigoAlumno(rs.getString("codigo_alumno"));
                Curso c = new Curso();
                c.setIdCurso(rs.getInt("id_curso"));
                c.setNombre(rs.getString("cnombre"));
                c.setCodigo(rs.getString("ccodigo"));
                Nota n = new Nota(a, c, rs.getString("periodo"),
                    rs.getDouble("nota1"),
                    rs.getDouble("nota2"),
                    rs.getDouble("nota3"));
                n.setIdNota(rs.getInt("id_nota"));
                lista.add(n);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
}