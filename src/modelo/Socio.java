package modelo;

public class Socio {
    private String nombre;
    private String apellidos;
    private String telefono;
    private int edad;
    private String tipoCuota;

    public Socio(String nombre, String apellidos, String telefono, int edad, String tipoCuota) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.edad = edad;
        this.tipoCuota = tipoCuota;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public String getTipoCuota() { return tipoCuota; }
    public void setTipoCuota(String tipoCuota) { this.tipoCuota = tipoCuota; }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + telefono + ")";
    }
}