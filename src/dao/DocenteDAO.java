package dao;
import model.Docente;
import model.enums.TipoContrato;
import model.interfaces.IDAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DocenteDAO implements IDAO<Docente> {
    private Connection conn;

    public DocenteDAO() {
        try { this.conn = Conexion.getInstancia(); }
        catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public boolean insertar(Docente d) {
        String sqlP = "INSERT INTO personas(tipo,nombre,apellido,email,telefono,dni) VALUES('DOCENTE',?,?,?,?,?)";
        String sqlD = "INSERT INTO docentes(id,especialidad,tipo_contrato,salario_base) VALUES(?,?,?,?)";
        try {
            conn.setAutoCommit(false);
            PreparedStatement ps1 = conn.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, d.getNombre());
            ps1.setString(2, d.getApellido());
            ps1.setString(3, d.getEmail());
            ps1.setString(4, d.getTelefono());
            ps1.setString(5, d.getDni());
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                int idGen = rs.getInt(1);
                d.setId(idGen);
                PreparedStatement ps2 = conn.prepareStatement(sqlD);
                ps2.setInt(1, idGen);
                ps2.setString(2, d.getEspecialidad());
                ps2.setString(3, d.getTipoContrato().name());
                ps2.setDouble(4, d.getSalarioBase());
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
    public boolean actualizar(Docente d) {
        String sqlP = "UPDATE personas SET nombre=?,apellido=?,email=?,telefono=?,dni=? WHERE id=?";
        String sqlD = "UPDATE docentes SET especialidad=?,tipo_contrato=?,salario_base=? WHERE id=?";
        try {
            PreparedStatement ps1 = conn.prepareStatement(sqlP);
            ps1.setString(1, d.getNombre());   ps1.setString(2, d.getApellido());
            ps1.setString(3, d.getEmail());    ps1.setString(4, d.getTelefono());
            ps1.setString(5, d.getDni());      ps1.setInt(6, d.getId());
            ps1.executeUpdate();
            PreparedStatement ps2 = conn.prepareStatement(sqlD);
            ps2.setString(1, d.getEspecialidad());
            ps2.setString(2, d.getTipoContrato().name());
            ps2.setDouble(3, d.getSalarioBase());
            ps2.setInt(4, d.getId());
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
    public Docente buscarPorId(int id) {
        String sql = "SELECT p.*,d.especialidad,d.tipo_contrato,d.salario_base " +
                     "FROM personas p JOIN docentes d ON p.id=d.id WHERE p.id=?";
        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapearDocente(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<Docente> listarTodos() {
        List<Docente> lista = new ArrayList<>();
        String sql = "SELECT p.*,d.especialidad,d.tipo_contrato,d.salario_base " +
                     "FROM personas p JOIN docentes d ON p.id=d.id ORDER BY p.apellido";
        try {
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) lista.add(mapearDocente(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    private Docente mapearDocente(ResultSet rs) throws SQLException {
        return new Docente(
            rs.getInt("id"),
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
}