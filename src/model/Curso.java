package model;

public class Curso {
    private int idCurso;
    private String codigo;
    private String nombre;
    private int creditos;
    private int ciclo;
    private Docente docente;
    private boolean activo;

    public Curso() {}

    public Curso(String codigo, String nombre, int creditos, int ciclo) {
        this.codigo   = codigo;
        this.nombre   = nombre;
        this.creditos = creditos;
        this.ciclo    = ciclo;
        this.activo   = true;
    }

    public Curso(int idCurso, String codigo, String nombre,
                 int creditos, int ciclo, Docente docente) {
        this(codigo, nombre, creditos, ciclo);
        this.idCurso = idCurso;
        this.docente = docente;
    }

    public String getInfo() {
        String doc = (docente != null)
            ? docente.getNombre() + " " + docente.getApellido()
            : "Sin asignar";
        return String.format("[%s] %s | %d créditos | Ciclo %d | Docente: %s",
            codigo, nombre, creditos, ciclo, doc);
    }

    public int getIdCurso()          { return idCurso; }
    public void setIdCurso(int i)    { this.idCurso = i; }
    public String getCodigo()        { return codigo; }
    public void setCodigo(String c)  { this.codigo = c; }
    public String getNombre()        { return nombre; }
    public void setNombre(String n)  { this.nombre = n; }
    public int getCreditos()         { return creditos; }
    public void setCreditos(int c)   { this.creditos = c; }
    public int getCiclo()            { return ciclo; }
    public void setCiclo(int c)      { this.ciclo = c; }
    public Docente getDocente()      { return docente; }
    public void setDocente(Docente d){ this.docente = d; }
    public boolean isActivo()        { return activo; }
    public void setActivo(boolean a) { this.activo = a; }

    @Override
    public String toString() { return "[" + codigo + "] " + nombre; }
}