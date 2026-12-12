package vista;

import modelo.Socio;
import utils.Avisos;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class PanelSocios extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] TIPOS_CUOTA = {"Básica", "Completa", "Estudiante"};
    private static final int SIN_SELECCION = -1;

    private final List<Socio> socios;

    private JTextField txtNombre;
    private JTextField txtApellidos;
    private JTextField txtTelefono;
    private JTextField txtEdad;
    private JComboBox<String> comboBoxCuota;

    private JButton btnAlta;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private JTable tablaSocios;
    private DefaultTableModel dlmModeloTabla;

    public PanelSocios(List<Socio> listaSocios) {
        this.socios = listaSocios;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        inicializarFormularioYBotones();
        inicializarTabla();
        configurarSeleccionTabla();
        actualizarTabla();
    }

    private void inicializarFormularioYBotones() {
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.add(crearPanelCampos(), BorderLayout.CENTER);
        panelSuperior.add(crearPanelBotones(), BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);
    }

    private JPanel crearPanelCampos() {
        JPanel panelCampos = new JPanel(new GridLayout(5, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos del socio"));

        txtNombre = new JTextField();
        txtApellidos = new JTextField();
        txtTelefono = new JTextField();
        txtEdad = new JTextField();
        comboBoxCuota = new JComboBox<>(TIPOS_CUOTA);

        agregarCampo(panelCampos, "Nombre:", txtNombre);
        agregarCampo(panelCampos, "Apellidos:", txtApellidos);
        agregarCampo(panelCampos, "Teléfono:", txtTelefono);
        agregarCampo(panelCampos, "Edad:", txtEdad);
        agregarCampo(panelCampos, "Tipo de cuota:", comboBoxCuota);

        return panelCampos;
    }

    private void agregarCampo(JPanel panel, String etiqueta, Component campo) {
        panel.add(new JLabel(etiqueta));
        panel.add(campo);
    }

    private JPanel crearPanelBotones() {
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));

        btnAlta = new JButton("Dar de Alta");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar Campos");

        btnAlta.addActionListener(e -> darDeAlta());
        btnModificar.addActionListener(e -> modificarSocio());
        btnEliminar.addActionListener(e -> eliminarSocio());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        for (JButton boton : List.of(btnAlta, btnModificar, btnEliminar, btnLimpiar)) {
            panelBotones.add(boton);
        }

        return panelBotones;
    }

    private void eliminarSocio() {
        int fila = tablaSocios.getSelectedRow();
        if (fila == SIN_SELECCION) { // Si no ha seleccionado ninguna tabla
            Avisos.mostrarAdvertencia(this, "Ningún socio seleccionado", "Selecciona primero un socio de la tabla para eliminarlo.");
            return;
        }

        Socio socioSeleccionado = socios.get(fila);
        if (Avisos.confirmar(this, "Confirmar eliminación", "¿Estás seguro que quieres eliminar a " + socioSeleccionado.getNombreCompleto() + "?")) {
            socios.remove(fila);
            actualizarTabla();
            limpiarFormulario();
        }
    }

    private void modificarSocio() {
        int fila = tablaSocios.getSelectedRow();
        if (fila == SIN_SELECCION) { // Si el user no ha seleccionado ninguna tabla
            Avisos.mostrarAdvertencia(this, "Ningún socio seleccionado", "Selecciona primero un socio de la tabla.");
            return;
        }

        Socio actualizado = leerYValidarSocio(fila);
        if (actualizado == null) return;

        socios.set(fila, actualizado);
        actualizarTabla();
        limpiarFormulario();
        Avisos.mostrarInfo(this, "Modificación completada", "Datos del socio actualizados.");
    }

    private void darDeAlta() {
        Socio nuevoSocio = leerYValidarSocio();
        if (nuevoSocio == null) return;

        socios.add(nuevoSocio);
        actualizarTabla();
        limpiarFormulario();
        Avisos.mostrarInfo(this, "Alta completada", "Socio dado de alta correctamente.");
    }

    private void limpiarFormulario() {
        for (JTextField campo : List.of(txtNombre, txtApellidos, txtTelefono, txtEdad)) { // cambiamos los .setText por un for:each que queda más limpio
            campo.setText("");
        }
        comboBoxCuota.setSelectedIndex(0);
        tablaSocios.clearSelection();
    }

    private void inicializarTabla() {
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

    private void configurarSeleccionTabla() {
        tablaSocios.getSelectionModel().addListSelectionListener(e -> {
            // Sin esto, el evento saltaría al pulsar y al soltar el ratón.
            if (e.getValueIsAdjusting()) return;

            int filaSeleccionada = tablaSocios.getSelectedRow();
            if (filaSeleccionada == SIN_SELECCION) return;

            Socio socio = socios.get(filaSeleccionada);
            txtNombre.setText(socio.getNombre());
            txtApellidos.setText(socio.getApellidos());
            txtTelefono.setText(socio.getTelefono());
            txtEdad.setText(String.valueOf(socio.getEdad()));
            comboBoxCuota.setSelectedItem(socio.getTipoCuota());
        });
    }

    private void actualizarTabla() {
        dlmModeloTabla.setRowCount(0); // borramos las filas visuales
        // con un foreach recorremos toda la tabla de socios
        for (Socio socio : socios) {
            dlmModeloTabla.addRow(new Object[]{
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getTelefono(),
                    socio.getEdad(),
                    socio.getTipoCuota()
            });
        }
    }
    private boolean existeDuplicado(String telefono, String nombreCompleto, int indiceIgnorado) {
        for (int i = 0; i < socios.size(); i++) {
            if (i == indiceIgnorado) continue; // cuando modifiquemos comprobamos si estamos en la posición del socio que estamos editando para, así, poder saltarlo

            Socio socio = socios.get(i);
            if (socio.getTelefono().equalsIgnoreCase(telefono) ||
                    socio.getNombreCompleto().equalsIgnoreCase(nombreCompleto)) {
                return true;
            }
        }
        return false;
    }
    private Socio leerYValidarSocio() {
        return leerYValidarSocio(SIN_SELECCION);
    }

    private Socio leerYValidarSocio(int indiceIgnorado) {
        String nombre = txtNombre.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String edadTexto = txtEdad.getText().trim();
        String cuota = String.valueOf(comboBoxCuota.getSelectedItem());

        if (nombre.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() || edadTexto.isEmpty()) {
            Avisos.mostrarError(this, "Error de validación", "Todos los campos son obligatorios.");
            return null;
        }

        Integer edad = parsearEdadValida(edadTexto);
        if (edad == null) {
            Avisos.mostrarError(this, "Edad no válida", "La edad debe ser un número entero mayor que 0.");
            return null;
        }

        String nombreCompleto = nombre + " " + apellidos;
        if (existeDuplicado(telefono, nombreCompleto, indiceIgnorado)) {
            Avisos.mostrarError(this, "Socio duplicado", "Ya existe otro socio con ese teléfono o nombre completo.");
            return null;
        }

        return new Socio(nombre, apellidos, telefono, edad, cuota);
    }

    private Integer parsearEdadValida(String edadTexto) {
        try {
            int edad = Integer.parseInt(edadTexto);
            return edad > 0 ? edad : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}