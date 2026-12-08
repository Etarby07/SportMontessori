package modelo;

public class Reserva {
    private Socio socio;
    private Actividad actividad;
    private String diaSemana;
    private int plazas;

    public Reserva(Socio socio, Actividad actividad, String diaSemana, int plazas) {
        this.socio = socio;
        this.actividad = actividad;
        this.diaSemana = diaSemana;
        this.plazas = plazas;
    }

    public Socio getSocio() { return socio; }
    public void setSocio(Socio socio) { this.socio = socio; }

    public Actividad getActividad() { return actividad; }
    public void setActividad(Actividad actividad) { this.actividad = actividad; }

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }

    public int getPlazas() { return plazas; }
    public void setPlazas(int plazas) { this.plazas = plazas; }
}