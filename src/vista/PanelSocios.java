package vista;

import modelo.Socio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class PanelSocios extends JPanel {
    private static final long serialVersionUID = 1L;

    // creamos la variable final de tipos de cuota para dejar un código más limpio, ref: 100cosas.dev
    private static final String[] TIPOS_CUOTA = {"Básica", "Completa", "Estudiante"};

    private ArrayList<Socio> socios;

    // Atributos pal formulario
    private JTextField txtNombre;
    private JTextField txtApellidos;
    private JTextField txtTelefono;
    private JTextField txtEdad;
    private JComboBox<String> comboBoxCuota;

    // Botones, la lógica todavia no la ponemos
    private JButton btnAlta;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private JTable tablaSocios;
    private DefaultTableModel dlmModeloTabla;

    public PanelSocios(ArrayList<Socio> listaSocios) {
        this.socios=listaSocios;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        inicializarFormularioYBotones();
        inicilizarTabla();
        configSeleccionTabla();

        // Dato de prueba para verificar que al hacer click en la fila suben los datos al formulario ya que todavía no hemos programado el dar de alta
        dlmModeloTabla.addRow(new Object[]{"Antonio", "Sanz", "600123456", 19, "Estudiante"});
    }

    private void inicializarFormularioYBotones() {
        JPanel panelSuperior = new JPanel(new BorderLayout(10,10));

        // GridLayout de 5 filas y 2 columnas con separación de 8 píxeles
        // 1 -> filas           2 -> columnas           3 -> pixeles         4-> pixeles

        JPanel panelCampos = new JPanel(new GridLayout(5,2, 8, 8));
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos del socio"));

        txtNombre = new JTextField();
        txtApellidos = new JTextField();
        txtTelefono = new JTextField();
        txtEdad = new JTextField();
        comboBoxCuota = new JComboBox<>(TIPOS_CUOTA);

        panelCampos.add(new JLabel("Nombre:"));
        panelCampos.add(txtNombre);
        panelCampos.add(new JLabel("Apellidos:"));
        panelCampos.add(txtApellidos);
        panelCampos.add(new JLabel("Teléfono:"));
        panelCampos.add(txtTelefono);
        panelCampos.add(new JLabel("Edad:"));
        panelCampos.add(txtEdad);
        panelCampos.add(new JLabel("Tipo de cuota:"));
        panelCampos.add(comboBoxCuota);

        // El panel delos botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        btnAlta = new JButton("Dar de Alta");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar Campos");

        // hoy solo programamos el botón Limpiar, usaremos el lambda para ahorrarnos toda la movida del run
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        // añadios al panel pero quiero mirar a ver si puedo hacerlo de alguna manera con un for:each
        panelBotones.add(btnAlta);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        // añadimos los dos paneles al panelSuperior
        panelSuperior.add(panelCampos, BorderLayout.CENTER);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        add(panelSuperior, BorderLayout.NORTH);
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtEdad.setText("");
        comboBoxCuota.setSelectedIndex(0);
        tablaSocios.clearSelection();
    }

    private void inicilizarTabla() {
        String[] columnas = {"Nombre", "Apellidos", "Teléfono", "Edad", "Tipo de Cuota"};

        // sobreescribimos el método isCelleditable para que no se pueda editar en la celda
        dlmModeloTabla = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaSocios = new JTable(dlmModeloTabla);

        // con single_selection solo podemos coger una fila al mismo tiempo
        tablaSocios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // ponemos el JScrollPane ya que si no no podremos ver los encabezados de las columnas
        JScrollPane scrollPane = new JScrollPane(tablaSocios);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Socios registrados"));

        // y lo añadimos
        add(scrollPane, BorderLayout.CENTER);
    }

    private void configSeleccionTabla() {
        // cada vez que el usuario de la app haga click o mueva la selección en la tabla saltará el "trigger"
        tablaSocios.getSelectionModel().addListSelectionListener(e -> {
            // ponemos getValueIsAdjusting para que al pulsar y soltar el ratón no salte dos veces
            if (!e.getValueIsAdjusting()) {
                int filaSeleccionada = tablaSocios.getSelectedRow();

                if (filaSeleccionada != -1) {
                    txtNombre.setText(dlmModeloTabla.getValueAt(filaSeleccionada, 0).toString());
                    txtApellidos.setText(dlmModeloTabla.getValueAt(filaSeleccionada, 1).toString());
                    txtTelefono.setText(dlmModeloTabla.getValueAt(filaSeleccionada, 2).toString());
                    txtEdad.setText(dlmModeloTabla.getValueAt(filaSeleccionada, 3).toString());
                    comboBoxCuota.setSelectedItem(dlmModeloTabla.getValueAt(filaSeleccionada, 4).toString());

                }
            }
        });
    }
}
