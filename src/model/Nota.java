package model;

public class Nota {
    private int idNota;
    private Alumno alumno;
    private Curso curso;
    private String periodo;
    private double nota1, nota2, nota3;
    private double notaFinal;

    public Nota() {}

    public Nota(Alumno alumno, Curso curso, String periodo,
                double nota1, double nota2, double nota3) {
        this.alumno   = alumno;
        this.curso    = curso;
        this.periodo  = periodo;
        this.nota1    = nota1;
        this.nota2    = nota2;
        this.nota3    = nota3;
        this.notaFinal = calcularPromedio();
    }

    public double calcularPromedio() {
        return (nota1 * 0.3) + (nota2 * 0.3) + (nota3 * 0.4);
    }

    public boolean estaAprobado() { return notaFinal >= 10.5; }

    public int getIdNota()           { return idNota; }
    public void setIdNota(int i)     { this.idNota = i; }
    public Alumno getAlumno()        { return alumno; }
    public void setAlumno(Alumno a)  { this.alumno = a; }
    public Curso getCurso()          { return curso; }
    public void setCurso(Curso c)    { this.curso = c; }
    public String getPeriodo()       { return periodo; }
    public void setPeriodo(String p) { this.periodo = p; }
    public double getNota1()         { return nota1; }
    public void setNota1(double n)   { this.nota1 = n; notaFinal = calcularPromedio(); }
    public double getNota2()         { return nota2; }
    public void setNota2(double n)   { this.nota2 = n; notaFinal = calcularPromedio(); }
    public double getNota3()         { return nota3; }
    public void setNota3(double n)   { this.nota3 = n; notaFinal = calcularPromedio(); }
    public double getNotaFinal()     { return notaFinal; }
}