package model;
import model.enums.EstadoMatricula;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Matricula {
    private int idMatricula;
    private Alumno alumno;
    private List<Curso> cursos;
    private LocalDate fecha;
    private String periodo;
    private EstadoMatricula estado;

    public Matricula() {
        this.cursos = new ArrayList<>();
        this.fecha  = LocalDate.now();
        this.estado = EstadoMatricula.ACTIVA;
    }

    public Matricula(Alumno alumno, String periodo) {
        this();
        this.alumno  = alumno;
        this.periodo = periodo;
    }

    public void agregarCurso(Curso c) { cursos.add(c); }

    public int calcularCreditosTotal() {
        return cursos.stream().mapToInt(Curso::getCreditos).sum();
    }

    public int getIdMatricula()              { return idMatricula; }
    public void setIdMatricula(int i)        { this.idMatricula = i; }
    public Alumno getAlumno()                { return alumno; }
    public void setAlumno(Alumno a)          { this.alumno = a; }
    public List<Curso> getCursos()           { return cursos; }
    public void setCursos(List<Curso> c)     { this.cursos = c; }
    public LocalDate getFecha()              { return fecha; }
    public void setFecha(LocalDate f)        { this.fecha = f; }
    public String getPeriodo()               { return periodo; }
    public void setPeriodo(String p)         { this.periodo = p; }
    public EstadoMatricula getEstado()       { return estado; }
    public void setEstado(EstadoMatricula e) { this.estado = e; }
}