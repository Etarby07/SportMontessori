package modelo;

public class Actividad {
    private String nombre;
    private int aforoMaximo;

    public Actividad(String nombre, int aforoMaximo) {
        this.nombre = nombre;
        this.aforoMaximo = aforoMaximo;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getAforoMaximo() { return aforoMaximo; }
    public void setAforoMaximo(int aforoMaximo) { this.aforoMaximo = aforoMaximo; }

    @Override
    public String toString() {
        return nombre + " (Máx: " + aforoMaximo + ")";
    }
}