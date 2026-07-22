package model;
import model.enums.TipoContrato;
import java.util.ArrayList;
import java.util.List;

public class Docente extends Persona {
    private String especialidad;
    private TipoContrato tipoContrato;
    private double salarioBase;
    private List<Curso> cursos;

    public Docente() { this.cursos = new ArrayList<>(); }

    public Docente(String nombre, String apellido, String email, String dni,
                   String especialidad, TipoContrato tipoContrato, double salarioBase) {
        super(nombre, apellido, email, dni);
        this.especialidad = especialidad;
        this.tipoContrato = tipoContrato;
        this.salarioBase  = salarioBase;
        this.cursos       = new ArrayList<>();
    }

    public Docente(int id, String nombre, String apellido, String email,
                   String telefono, String dni, String especialidad,
                   TipoContrato tipoContrato, double salarioBase) {
        super(id, nombre, apellido, email, telefono, dni);
        this.especialidad = especialidad;
        this.tipoContrato = tipoContrato;
        this.salarioBase  = salarioBase;
        this.cursos       = new ArrayList<>();
    }

    @Override
    public double calcularPago() {
        return switch (tipoContrato) {
            case TIEMPO_COMPLETO -> salarioBase * 1.30;
            case TIEMPO_PARCIAL  -> salarioBase * 1.15;
            case POR_HORAS       -> salarioBase;
        };
    }

    @Override
    public String generarReporte() {
        return String.format("DOCENTE | %s | Esp: %s | Contrato: %s | Pago: S/%.2f",
            getDatosCompletos(), especialidad, tipoContrato, calcularPago());
    }

    public void asignarCurso(Curso c) { cursos.add(c); }

    public String getEspecialidad()             { return especialidad; }
    public void setEspecialidad(String e)       { this.especialidad = e; }
    public TipoContrato getTipoContrato()       { return tipoContrato; }
    public void setTipoContrato(TipoContrato t) { this.tipoContrato = t; }
    public double getSalarioBase()              { return salarioBase; }
    public void setSalarioBase(double s)        { this.salarioBase = s; }
    public List<Curso> getCursos()              { return cursos; }
}