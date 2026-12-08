package vista;

import java.awt.BorderLayout;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import modelo.Actividad;
import modelo.Reserva;
import modelo.Socio;

public class Ventana extends JFrame {

    private static final long serialVersionUID = 1L;

    // Listas compartidas por toda la aplicación
    private ArrayList<Socio> listaSocios;
    private ArrayList<Actividad> listaActividades;
    private ArrayList<Reserva> listaReservas;

    private JTabbedPane tabbedPane;

    public Ventana() {
        listaSocios = new ArrayList<>();
        listaActividades = new ArrayList<>();
        listaReservas = new ArrayList<>();
        cargarActividadesIniciales();

        setTitle("sportSanz - Gestión de Centro Deportivo");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        crearMenu();
        crearPestanias(); // pestanias en vez de "pestañas" por la codificación UTF-8, se explica en este vídeo: https://youtu.be/LJ_HY0AKZnM
    }

    private void cargarActividadesIniciales() {
        listaActividades.add(new Actividad("Yoga", 15));
        listaActividades.add(new Actividad("Spinning", 20));
        listaActividades.add(new Actividad("Pilates", 12));
        listaActividades.add(new Actividad("CrossFit", 10));
        listaActividades.add(new Actividad("Boxeo", 14));
    }

    private void crearMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(itemSalir);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemAcercaDe = new JMenuItem("Acerca de");
        itemAcercaDe.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "sportSanz - Aplicación de gestión de gimnasio",
                "Acerca de",
                JOptionPane.INFORMATION_MESSAGE));
        menuAyuda.add(itemAcercaDe);

        menuBar.add(menuArchivo);
        menuBar.add(menuAyuda);
        setJMenuBar(menuBar);
    }

    private void crearPestanias() {
        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Gestión de Socios", crearPanelProvisional("Panel Socios (Paso 2)"));
        tabbedPane.addTab("Actividades y Reservas", crearPanelProvisional("Panel Reservas (Paso 4)"));
        tabbedPane.addTab("Gráficas", crearPanelProvisional("Panel Gráficas (Paso 5)"));
        tabbedPane.addTab("Ocupación", crearPanelProvisional("Panel Ocupación (Paso 6)"));

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel crearPanelProvisional(String texto) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(texto, SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }
}