package model;
import model.interfaces.Calculable;

public abstract class Persona implements Calculable {
    protected int id;
    protected String nombre;
    protected String apellido;
    protected String email;
    protected String telefono;
    protected String dni;

    public Persona() {}

    public Persona(String nombre, String apellido, String email, String dni) {
        this.nombre   = nombre;
        this.apellido = apellido;
        this.email    = email;
        this.dni      = dni;
    }

    public Persona(int id, String nombre, String apellido, String email, String telefono, String dni) {
        this(nombre, apellido, email, dni);
        this.id       = id;
        this.telefono = telefono;
    }

    public String getDatosCompletos() {
        return nombre + " " + apellido + " | DNI: " + dni + " | " + email;
    }

    @Override public abstract double calcularPago();
    @Override public abstract String generarReporte();

    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }
    public String getNombre()        { return nombre; }
    public void setNombre(String n)  { this.nombre = n; }
    public String getApellido()      { return apellido; }
    public void setApellido(String a){ this.apellido = a; }
    public String getEmail()         { return email; }
    public void setEmail(String e)   { this.email = e; }
    public String getTelefono()      { return telefono; }
    public void setTelefono(String t){ this.telefono = t; }
    public String getDni()           { return dni; }
    public void setDni(String d)     { this.dni = d; }

    @Override
    public String toString() { return getDatosCompletos(); }
}