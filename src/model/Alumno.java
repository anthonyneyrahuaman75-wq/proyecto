package model;
import model.enums.EstadoAlumno;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Alumno extends Persona {
    private String codigoAlumno;
    private LocalDate fechaIngreso;
    private int creditosAcumulados;
    private EstadoAlumno estado;
    private List<Matricula> matriculas;

    public Alumno() {
        this.matriculas = new ArrayList<>();
        this.estado = EstadoAlumno.ACTIVO;
    }

    public Alumno(String nombre, String apellido, String email, String dni, String codigoAlumno) {
        super(nombre, apellido, email, dni);
        this.codigoAlumno = codigoAlumno;
        this.fechaIngreso = LocalDate.now();
        this.estado       = EstadoAlumno.ACTIVO;
        this.matriculas   = new ArrayList<>();
    }

    public Alumno(int id, String nombre, String apellido, String email,
                  String telefono, String dni, String codigoAlumno,
                  LocalDate fechaIngreso, int creditos, EstadoAlumno estado) {
        super(id, nombre, apellido, email, telefono, dni);
        this.codigoAlumno       = codigoAlumno;
        this.fechaIngreso       = fechaIngreso;
        this.creditosAcumulados = creditos;
        this.estado             = estado;
        this.matriculas         = new ArrayList<>();
    }

    @Override
    public double calcularPago() { return 0.0; }

    @Override
    public String generarReporte() {
        return String.format("ALUMNO | Cód: %s | %s | Créditos: %d | Estado: %s",
            codigoAlumno, getDatosCompletos(), creditosAcumulados, estado);
    }

    public void agregarMatricula(Matricula m) { this.matriculas.add(m); }

    public String getCodigoAlumno()              { return codigoAlumno; }
    public void setCodigoAlumno(String c)        { this.codigoAlumno = c; }
    public LocalDate getFechaIngreso()           { return fechaIngreso; }
    public void setFechaIngreso(LocalDate f)     { this.fechaIngreso = f; }
    public int getCreditosAcumulados()           { return creditosAcumulados; }
    public void setCreditosAcumulados(int c)     { this.creditosAcumulados = c; }
    public EstadoAlumno getEstado()              { return estado; }
    public void setEstado(EstadoAlumno e)        { this.estado = e; }
    public List<Matricula> getMatriculas()       { return matriculas; }
}
