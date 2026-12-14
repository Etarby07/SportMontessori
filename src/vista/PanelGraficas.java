package vista;

import modelo.Actividad;
import modelo.Reserva;
import utils.Colores;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PanelGraficas extends JPanel {
    private static final long serialVersionUID = 1L;

    private final List<Actividad> actividades;
    private final List<Reserva> reservas;

    public PanelGraficas(List<Actividad> listaActividades, List<Reserva> listaReservas) {
        // Recibimos las mismas listas de Ventana por referencia, así los cambios se ven aquí al momento
        this.actividades = listaActividades;
        this.reservas = listaReservas;

        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Limpia el fondo antes de dibujar

        Graphics2D g2d = (Graphics2D) g;
        // Activamos el suavizado de bordes y texto para que no se vea pixelado
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Título de la gráfica
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString("Plazas reservadas por actividad (Total semanal)", 40, 45);

        if (actividades.isEmpty()) {
            return;
        }

        // 1. Calculamos el máximo de plazas reservadas para usarlo como referencia (100% del ancho)
        int maxPlazas = 0;
        for (Actividad act : actividades) {
            int total = calcularTotalPlazasActividad(act);
            if (total > maxPlazas) {
                maxPlazas = total;
            }
        }

        // Si todavía no hay ninguna reserva hecha, mostramos un aviso centrado y salimos
        if (maxPlazas == 0) {
            g2d.setColor(Color.GRAY);
            g2d.setFont(new Font("Arial", Font.ITALIC, 14));
            g2d.drawString("Aun no hay reservas registradas para mostrar estadisticas.", 40, 100);
            return;
        }

        // 2. Coordenadas y dimensiones base para dibujar las barras horizontales
        int margenIzquierdo = 150;
        int margenDerecho = 80;
        int yActual = 90;
        int altoBarra = 36;
        int separacion = 22;
        // Usamos getWidth() para que si estiras la ventana la gráfica se adapte y no quede cortada
        int anchoMaximoBarra = getWidth() - margenIzquierdo - margenDerecho;

        // Línea vertical del eje Y
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawLine(margenIzquierdo - 10, 75, margenIzquierdo - 10, 75 + actividades.size() * (altoBarra + separacion));

        // 3. Dibujamos una fila por cada actividad
        for (int i = 0; i < actividades.size(); i++) {
            Actividad act = actividades.get(i);
            int plazasReservadas = calcularTotalPlazasActividad(act);

            // Regla de tres para sacar el ancho en píxeles de esta barra (casteamos a double pa que no dé 0 al dividir enteros)
            int anchoBarra = (int) (((double) plazasReservadas / maxPlazas) * anchoMaximoBarra);

            // Nombre de la actividad a la izquierda
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 13));
            g2d.drawString(act.getNombre(), 40, yActual + 23);

            // Rectángulo coloreado de la barra (con el módulo % damos la vuelta al array de colores sin pasarnos de índice)
            Color colorBarra = Colores.PALETA_BARRAS[i % Colores.PALETA_BARRAS.length];
            g2d.setColor(colorBarra);
            g2d.fillRoundRect(margenIzquierdo, yActual, anchoBarra, altoBarra, 8, 8);

            // Número de plazas justo al final de la barra
            g2d.setColor(Color.DARK_GRAY);
            g2d.setFont(new Font("Arial", Font.PLAIN, 13));
            g2d.drawString(plazasReservadas + " plazas", margenIzquierdo + anchoBarra + 10, yActual + 23);

            yActual += altoBarra + separacion;
        }
    }

    private int calcularTotalPlazasActividad(Actividad actividad) {
        int total = 0;
        for (Reserva r : reservas) {
            if (r.getActividad().equals(actividad)) {
                total += r.getPlazas();
            }
        }
        return total;
    }
}