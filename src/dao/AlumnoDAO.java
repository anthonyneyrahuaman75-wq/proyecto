package dao;
import model.Alumno;
import model.enums.EstadoAlumno;
import model.interfaces.IDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlumnoDAO implements IDAO<Alumno> {
    private Connection conn;

    public AlumnoDAO() {
        try { this.conn = Conexion.getInstancia(); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public boolean insertar(Alumno a) {
        String sqlP = "INSERT INTO personas(tipo,nombre,apellido,email,telefono,dni) VALUES('ALUMNO',?,?,?,?,?)";
        String sqlA = "INSERT INTO alumnos(id,codigo_alumno,fecha_ingreso,estado) VALUES(?,?,?,?)";
        try {
            conn.setAutoCommit(false);
            PreparedStatement ps1 = conn.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, a.getNombre());
            ps1.setString(2, a.getApellido());
            ps1.setString(3, a.getEmail());
            ps1.setString(4, a.getTelefono());
            ps1.setString(5, a.getDni());
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                int idGen = rs.getInt(1);
                a.setId(idGen);
                PreparedStatement ps2 = conn.prepareStatement(sqlA);
                ps2.setInt(1, idGen);
                ps2.setString(2, a.getCodigoAlumno());
                ps2.setDate(3, Date.valueOf(a.getFechaIngreso()));
                ps2.setString(4, a.getEstado().name());
                ps2.executeUpdate();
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
    public boolean actualizar(Alumno a) {
        String sqlP = "UPDATE personas SET nombre=?,apellido=?,email=?,telefono=?,dni=? WHERE id=?";
        String sqlA = "UPDATE alumnos SET codigo_alumno=?,estado=?,creditos_acum=? WHERE id=?";
        try {
            PreparedStatement ps1 = conn.prepareStatement(sqlP);
            ps1.setString(1, a.getNombre());   ps1.setString(2, a.getApellido());
            ps1.setString(3, a.getEmail());    ps1.setString(4, a.getTelefono());
            ps1.setString(5, a.getDni());      ps1.setInt(6, a.getId());
            ps1.executeUpdate();
            PreparedStatement ps2 = conn.prepareStatement(sqlA);
            ps2.setString(1, a.getCodigoAlumno());
            ps2.setString(2, a.getEstado().name());
            ps2.setInt(3, a.getCreditosAcumulados());
            ps2.setInt(4, a.getId());
            ps2.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean eliminar(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM personas WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public Alumno buscarPorId(int id) {
        String sql = "SELECT p.*,a.codigo_alumno,a.fecha_ingreso,a.creditos_acum,a.estado " +
                     "FROM personas p JOIN alumnos a ON p.id=a.id WHERE p.id=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearAlumno(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<Alumno> listarTodos() {
        List<Alumno> lista = new ArrayList<>();
        String sql = "SELECT p.*,a.codigo_alumno,a.fecha_ingreso,a.creditos_acum,a.estado " +
                     "FROM personas p JOIN alumnos a ON p.id=a.id ORDER BY a.codigo_alumno";
        try {
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) lista.add(mapearAlumno(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public Alumno buscarPorCodigo(String codigo) {
        String sql = "SELECT p.*,a.codigo_alumno,a.fecha_ingreso,a.creditos_acum,a.estado " +
                     "FROM personas p JOIN alumnos a ON p.id=a.id WHERE a.codigo_alumno=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearAlumno(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private Alumno mapearAlumno(ResultSet rs) throws SQLException {
        return new Alumno(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("apellido"),
            rs.getString("email"),
            rs.getString("telefono"),
            rs.getString("dni"),
            rs.getString("codigo_alumno"),
            rs.getDate("fecha_ingreso").toLocalDate(),
            rs.getInt("creditos_acum"),
            EstadoAlumno.valueOf(rs.getString("estado"))
        );
    }
}
