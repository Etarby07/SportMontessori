package vista;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.JDialog;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import modelo.Actividad;
import modelo.Reserva;
import modelo.Socio;
import utils.Avisos;
import utils.Musiquita;

public class Ventana extends JFrame {

    private static final long serialVersionUID = 1L;

    // Listas compartidas por toda la aplicación (se pasan por referencia a los paneles pa que todos vean los mismos datos)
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

        // Actualizamos cada pestaña justo cuando el usuario entra en ella en vez de ir avisando desde cada botón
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

        lblPortada = new JLabel("[Audio]", SwingConstants.CENTER);
        lblPortada.setPreferredSize(new Dimension(46, 46));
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

        JPanel panelDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        panelDerecha.setOpaque(false);

        JButton btnSignificado = new JButton("Significado");
        btnSignificado.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarSignificadoCancion();
            }
        });

        JButton btnLyrics = new JButton("Lyrics");
        btnLyrics.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarLyricsCancion();
            }
        });

        JButton btnMeme = new JButton("?");
        btnMeme.setFont(new Font("Arial", Font.BOLD, 14));
        btnMeme.setBackground(new Color(241, 196, 15));
        btnMeme.setForeground(Color.BLACK);
        btnMeme.setFocusPainted(false);
        btnMeme.setToolTipText("¿Por qué hay tantos if / else if?");
        btnMeme.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarMemeIfElse();
            }
        });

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

        panelDerecha.add(btnSignificado);
        panelDerecha.add(btnLyrics);
        panelDerecha.add(btnMeme);
        panelDerecha.add(btnSilenciar);

        panelReproductor.add(panelIzquierda, BorderLayout.WEST);
        panelReproductor.add(panelDerecha, BorderLayout.EAST);

        add(panelReproductor, BorderLayout.SOUTH);
    }

    // Cargamos la fuente desde res/ y si por lo que sea no está el archivo ponemos Serif por defecto para que no pete
    private Font cargarFuenteLyrics(float tamanio) {
        try {
            File archivoFuente = new File("res/PlayfairDisplay-Italic.ttf");
            if (archivoFuente.exists()) {
                Font fuenteBase = Font.createFont(Font.TRUETYPE_FONT, archivoFuente);
                return fuenteBase.deriveFont(tamanio);
            }
        } catch (FontFormatException | IOException ex) {
            System.err.println("No se pudo cargar la fuente personalizada: " + ex.getMessage());
        }
        return new Font("Serif", Font.ITALIC, (int) tamanio);
    }

    private void mostrarLyricsCancion() {
        int pestania = tabbedPane.getSelectedIndex();
        String textoLyrics = Musiquita.obtenerLyrics(pestania);

        // Ponemos modal = true para que no puedas tocar la ventana de atrás hasta cerrar esta
        JDialog dialogo = new JDialog(this, "Lyrics", true);
        dialogo.setSize(450, 420);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout());

        JTextArea areaTexto = new JTextArea(textoLyrics);
        areaTexto.setEditable(false);
        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);
        areaTexto.setFont(cargarFuenteLyrics(16f));
        areaTexto.setBackground(new Color(250, 248, 242));
        areaTexto.setForeground(new Color(34, 47, 62));
        areaTexto.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));
        areaTexto.setCaretPosition(0); // Para que el scroll empiece arriba del todo

        JScrollPane scroll = new JScrollPane(areaTexto);
        scroll.setBorder(null);

        dialogo.add(scroll, BorderLayout.CENTER);
        dialogo.setVisible(true);
    }

    private void mostrarSignificadoCancion() {
        int pestania = tabbedPane.getSelectedIndex();
        String textoSignificado = Musiquita.obtenerSignificado(pestania);

        JDialog dialogo = new JDialog(this, "Significado de la canción", true);
        dialogo.setSize(430, 260);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout());

        JTextArea areaTexto = new JTextArea(textoSignificado);
        areaTexto.setEditable(false);
        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);
        areaTexto.setFont(cargarFuenteLyrics(15f));
        areaTexto.setBackground(new Color(253, 251, 245));
        areaTexto.setForeground(new Color(44, 62, 80));
        areaTexto.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JScrollPane scroll = new JScrollPane(areaTexto);
        scroll.setBorder(null);

        dialogo.add(scroll, BorderLayout.CENTER);
        dialogo.setVisible(true);
    }
    private void mostrarMemeIfElse() {
        JDialog dialogoMeme = new JDialog(this, "Arquitectura avanzada", true);
        dialogoMeme.setLayout(new BorderLayout(10, 10));

        File archivoMeme = new File("res/if_elseif_meme.png");
        if (archivoMeme.exists()) {
            ImageIcon iconoOriginal = new ImageIcon("res/if_elseif_meme.png");
            int anchoMax = 550;
            int ancho = iconoOriginal.getIconWidth();
            int alto = iconoOriginal.getIconHeight();
            // Redimensionamos manteniendo la proporción para que el meme no se deforme ni se salga de pantalla
            if (ancho > anchoMax) {
                alto = (alto * anchoMax) / ancho;
                ancho = anchoMax;
            }
            Image imgEscalada = iconoOriginal.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            JLabel lblImagen = new JLabel(new ImageIcon(imgEscalada));
            lblImagen.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            dialogoMeme.add(lblImagen, BorderLayout.CENTER);
        } else {
            JLabel lblError = new JLabel("No se encontró res/if_elseif_meme.png", SwingConstants.CENTER);
            lblError.setPreferredSize(new Dimension(350, 150));
            dialogoMeme.add(lblError, BorderLayout.CENTER);
        }

        dialogoMeme.pack();
        dialogoMeme.setLocationRelativeTo(this);
        dialogoMeme.setVisible(true);
    }

    private void cambiarMusicaPestania(int pestania) {
        String rutaAudio = "";
        String rutaPortada = "";

        // Nosotros usaremos la estructura para los nombres de audios nombrePestania_nombreSong_autor/autoresSong
        if (pestania == 0) {
            rutaAudio = "audios/socios_Scared_HalfAnOrange.wav";
            rutaPortada = "audios/socios.png";
        } else if (pestania == 1) {
            rutaAudio = "audios/reservas_PeopleWatching_SamFender.wav";
            rutaPortada = "audios/reservas.png";
        } else if (pestania == 2) {
            rutaAudio = "audios/graficas_HappyXmas_JohnLennon.wav";
            rutaPortada = "audios/graficas.png";
        } else if (pestania == 3) {
            rutaAudio = "audios/ocupacion_MtWhateverest_TheF16s.wav";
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
            Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(44, 44, Image.SCALE_SMOOTH);
            lblPortada.setIcon(new ImageIcon(imagenEscalada));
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