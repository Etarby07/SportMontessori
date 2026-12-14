package vista;

import modelo.Actividad;
import modelo.Reserva;
import utils.Colores;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class PanelOcupacion extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] DIAS_SEMANA = {
            "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado", "Domingo"
    };

    private final List<Actividad> actividades;
    private final List<Reserva> reservas;

    private JComboBox<Actividad> comboActividad;
    private JComboBox<String> comboDia;
    private JLabel lblDetalle;

    private Timer timerAnimacion;
    private int porcentajeActual = 0;
    private int porcentajeObjetivo = 0;

    public PanelOcupacion(List<Actividad> listaActividades, List<Reserva> listaReservas) {
        this.actividades = listaActividades;
        this.reservas = listaReservas;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        crearPanelControles();
        crearTimer();
        actualizarOcupacion();
    }

    private void crearPanelControles() {
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Consulta de ocupacion en tiempo real"));

        comboActividad = new JComboBox<>(actividades.toArray(new Actividad[0]));
        comboDia = new JComboBox<>(DIAS_SEMANA);
        lblDetalle = new JLabel("0 / 0 plazas");
        lblDetalle.setFont(new Font("Arial", Font.BOLD, 13));

        ActionListener listenerCambio = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarOcupacion();
            }
        };

        comboActividad.addActionListener(listenerCambio);
        comboDia.addActionListener(listenerCambio);

        panelSuperior.add(new JLabel("Actividad:"));
        panelSuperior.add(comboActividad);
        panelSuperior.add(new JLabel("Dia:"));
        panelSuperior.add(comboDia);
        panelSuperior.add(lblDetalle);

        add(panelSuperior, BorderLayout.NORTH);
    }

    private void crearTimer() {
        // Usamos el Timer de Swing en vez de Thread.sleep() para no congelar la interfaz mientras sube la barra,
        // además corre en el mismo hilo de Swing (EDT) y nos ahorra líos al llamar a repaint()
        timerAnimacion = new Timer(15, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (porcentajeActual < porcentajeObjetivo) {
                    porcentajeActual++;
                    repaint();
                } else if (porcentajeActual > porcentajeObjetivo) {
                    porcentajeActual--;
                    repaint();
                } else {
                    // Paramos el timer al llegar para que no se quede ejecutando en bucle gastando CPU
                    timerAnimacion.stop();
                }
            }
        });
    }

    public void actualizarOcupacion() {
        Actividad actividad = (Actividad) comboActividad.getSelectedItem();
        String dia = String.valueOf(comboDia.getSelectedItem());
        if (actividad == null) {
            return;
        }

        int ocupadas = calcularPlazasOcupadas(actividad, dia);
        int aforoMax = actividad.getAforoMaximo();

        lblDetalle.setText(ocupadas + " / " + aforoMax + " plazas ocupadas");

        // Calculamos el porcentaje objetivo (tope 100, esto lo hacemos por seguridad para que no pueda tener más de 100 y haya más entradas que stock)
        if (aforoMax > 0) {
            porcentajeObjetivo = Math.min(100, (ocupadas * 100) / aforoMax);
        } else {
            porcentajeObjetivo = 0;
        }

        // Arrancamos la animación desde 0 cada vez que se consulta o cambia la selección
        porcentajeActual = 0;
        repaint();
        timerAnimacion.start();
    }

    private int calcularPlazasOcupadas(Actividad actividad, String dia) {
        int total = 0;
        for (Reserva r : reservas) {
            if (r.getActividad().equals(actividad) && r.getDiaSemana().equalsIgnoreCase(dia)) {
                total += r.getPlazas();
            }
        }
        return total;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int anchoBarra = 110;
        int altoMaximoBarra = 260;
        int xBarra = (getWidth() - anchoBarra) / 2;
        int yBarra = 120;

        // Fondo gris claro de la barra completa (100%)
        g2d.setColor(new Color(235, 235, 235));
        g2d.fillRoundRect(xBarra, yBarra, anchoBarra, altoMaximoBarra, 12, 12);

        // Elegimos el color según los umbrales de ocupación
        if (porcentajeActual < 50) {
            g2d.setColor(Colores.VERDE); // Verde (cuando sea menor que el 50%)
        } else if (porcentajeActual <= 80) {
            g2d.setColor(Colores.NARANJA); // Naranja ( cuadno esté entre el 50% y el 80%)
        } else {
            g2d.setColor(Colores.ROJO);  // Rojo (cuando la ocupacion sea mayor que el 80%)
        }

        // Calculamos cuántos pixeles de alto corresponden al porcentajeActual
        int altoRelleno = (altoMaximoBarra * porcentajeActual) / 100;
        // Restamos altoRelleno al borde inferior para que crezca hacia arriba ya que en swing la "y" está arriba
        int yRelleno = yBarra + (altoMaximoBarra - altoRelleno);

        if (altoRelleno > 0) {
            g2d.fillRoundRect(xBarra, yRelleno, anchoBarra, altoRelleno, 12, 12);
        }

        // Borde exterior de la barra
        g2d.setColor(Color.GRAY);
        g2d.drawRoundRect(xBarra, yBarra, anchoBarra, altoMaximoBarra, 12, 12);

        // Ponemos el texto en grande con el porcentaje debajo de la barra
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        String textoPorcentaje = porcentajeActual + "%";
        int anchoTexto = g2d.getFontMetrics().stringWidth(textoPorcentaje);
        g2d.drawString(textoPorcentaje, (getWidth() - anchoTexto) / 2, yBarra + altoMaximoBarra + 40);
    }
}