package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import modelo.Actividad;
import modelo.Reserva;
import modelo.Socio;
import utils.Avisos;
import utils.Musiquita;

public class Ventana extends JFrame {

    private static final long serialVersionUID = 1L;

    // Listas compartidas por toda la aplicación
    private ArrayList<Socio> listaSocios;
    private ArrayList<Actividad> listaActividades;
    private ArrayList<Reserva> listaReservas;

    private JTabbedPane tabbedPane;
    private PanelReservas panelReservas;
    private PanelGraficas panelGraficas;
    private PanelOcupacion panelOcupacion;

    // Componentes del mini-reproductor inferior
    private JLabel lblPortada;
    private JLabel lblTituloCancion;
    private JLabel lblAutorCancion;
    private JButton btnSilenciar;
    private boolean silenciado = false;

    public Ventana() {
        listaSocios = new ArrayList<>();
        listaActividades = new ArrayList<>();
        listaReservas = new ArrayList<>();
        cargarActividadesIniciales();

        setTitle("sportSanz - Gestion de Centro Deportivo");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        crearMenu();
        crearPestanias(); // pestanias en vez de "pestañas" por la codificación UTF-8, se explica en este vídeo: https://youtu.be/LJ_HY0AKZnM
        crearBarraReproductor();

        // Arrancamos con la música de la primera pestaña
        cambiarMusicaPestania(0);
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
        itemAcercaDe.addActionListener(e -> Avisos.mostrarInfo(
                this,
                "Acerca de",
                "sportSanz - Aplicacion de gestion de gimnasio"));
        menuAyuda.add(itemAcercaDe);

        menuBar.add(menuArchivo);
        menuBar.add(menuAyuda);
        setJMenuBar(menuBar);
    }

    private void crearPestanias() {
        tabbedPane = new JTabbedPane();

        PanelSocios panelSocios = new PanelSocios(listaSocios);
        panelReservas = new PanelReservas(listaSocios, listaActividades, listaReservas);
        panelGraficas = new PanelGraficas(listaActividades, listaReservas);
        panelOcupacion = new PanelOcupacion(listaActividades, listaReservas);

        tabbedPane.addTab("Gestion de Socios", panelSocios);
        tabbedPane.addTab("Actividades y Reservas", panelReservas);
        tabbedPane.addTab("Graficas", panelGraficas);
        tabbedPane.addTab("Ocupacion", panelOcupacion);

        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int pestania = tabbedPane.getSelectedIndex();

                if (pestania == 1) {
                    panelReservas.cargarComboSocios();
                } else if (pestania == 2) {
                    panelGraficas.repaint();
                } else if (pestania == 3) {
                    panelOcupacion.actualizarOcupacion();
                }

                cambiarMusicaPestania(pestania);
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
    }

    private void crearBarraReproductor() {
        JPanel panelReproductor = new JPanel(new BorderLayout(12, 5));
        panelReproductor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));
        panelReproductor.setBackground(new Color(245, 245, 245));

        JPanel panelIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelIzquierda.setOpaque(false);

        lblPortada = new JLabel("Sin portada", SwingConstants.CENTER);
        lblPortada.setPreferredSize(new Dimension(44, 44));
        lblPortada.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JPanel panelTextos = new JPanel(new GridLayout(2, 1));
        panelTextos.setOpaque(false);
        lblTituloCancion = new JLabel("Sin canción");
        lblTituloCancion.setFont(new Font("Arial", Font.BOLD, 13));
        lblAutorCancion = new JLabel("-");
        lblAutorCancion.setFont(new Font("Arial", Font.ITALIC, 11));
        lblAutorCancion.setForeground(Color.DARK_GRAY);

        panelTextos.add(lblTituloCancion);
        panelTextos.add(lblAutorCancion);

        panelIzquierda.add(lblPortada);
        panelIzquierda.add(panelTextos);

        btnSilenciar = new JButton("Silenciar");
        btnSilenciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                silenciado = !silenciado;
                if (silenciado) {
                    Musiquita.detener();
                    btnSilenciar.setText("Activar sonido");
                } else {
                    btnSilenciar.setText("Silenciar");
                    cambiarMusicaPestania(tabbedPane.getSelectedIndex());
                }
            }
        });

        panelReproductor.add(panelIzquierda, BorderLayout.WEST);
        panelReproductor.add(btnSilenciar, BorderLayout.EAST);

        add(panelReproductor, BorderLayout.SOUTH);
    }

    private void cambiarMusicaPestania(int pestania) {
        String rutaAudio = "";
        String rutaPortada = "";

        // Pon aquí el nombre exacto de tus archivos: prefijo_nombrecancion_autorcancion.wav
        if (pestania == 0) {
            rutaAudio = "audios/socios_NombreCancion_AutorCancion.wav";
            rutaPortada = "audios/socios.png";
        } else if (pestania == 1) {
            rutaAudio = "audios/reservas_NombreCancion_AutorCancion.wav";
            rutaPortada = "audios/reservas.png";
        } else if (pestania == 2) {
            rutaAudio = "audios/graficas_NombreCancion_AutorCancion.wav";
            rutaPortada = "audios/graficas.png";
        } else if (pestania == 3) {
            rutaAudio = "audios/ocupacion_NombreCancion_AutorCancion.wav";
            rutaPortada = "audios/ocupacion.png";
        }

        // Sacamos título y autor separando el nombre del archivo por "_"
        String nombreArchivo = new File(rutaAudio).getName().replace(".wav", "");
        String[] partes = nombreArchivo.split("_");
        if (partes.length >= 3) {
            lblTituloCancion.setText(partes[1]);
            lblAutorCancion.setText(partes[2]);
        } else {
            lblTituloCancion.setText(nombreArchivo);
            lblAutorCancion.setText("Desconocido");
        }

        // Cargamos y escalamos la carátula a 44x44
        File imgFile = new File(rutaPortada);
        if (imgFile.exists()) {
            ImageIcon iconoOriginal = new ImageIcon(rutaPortada);
            Image imgEscalada = iconoOriginal.getImage().getScaledInstance(44, 44, Image.SCALE_SMOOTH);
            lblPortada.setIcon(new ImageIcon(imgEscalada));
            lblPortada.setText("");
        } else {
            lblPortada.setIcon(null);
            lblPortada.setText("♪");
        }

        if (!silenciado) {
            Musiquita.reproducirMusiquita(rutaAudio);
        }
    }
}