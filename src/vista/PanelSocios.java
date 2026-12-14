package vista;

import modelo.Socio;
import utils.Avisos;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class PanelSocios extends JPanel {
    private static final long serialVersionUID = 1L; // lo ponemos para que así que no se nos queje el Intel
    private static final String[] TIPOS_CUOTA = {"Basica", "Completa", "Estudiante"};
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

        crearFormulario();
        crearTabla();
        eventosTabla();
        actualizarTabla();
    }

    private void crearFormulario() {
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.add(crearPanelDeCampos(), BorderLayout.CENTER);
        panelSuperior.add(crearPanelBotones(), BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);
    }

    private JPanel crearPanelDeCampos() {
        JPanel panelCampos = new JPanel(new GridLayout(5, 2, 8, 8));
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
        panelCampos.add(new JLabel("Telefono:"));
        panelCampos.add(txtTelefono);
        panelCampos.add(new JLabel("Edad:"));
        panelCampos.add(txtEdad);
        panelCampos.add(new JLabel("Tipo de cuota:"));
        panelCampos.add(comboBoxCuota);

        return panelCampos;
    }

    private JPanel crearPanelBotones() {
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));

        btnAlta = new JButton("Dar de Alta");
        btnModificar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar Campos");

        btnAlta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                darDeAlta();
            }
        });

        btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarSocio();
            }
        });

        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarSocio();
            }
        });

        btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFormulario();
            }
        });

        panelBotones.add(btnAlta);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        return panelBotones;
    }

    private void eliminarSocio() {
        int fila = tablaSocios.getSelectedRow();
        if (fila == SIN_SELECCION) { // Si no ha seleccionado ninguna fila
            Avisos.mostrarAdvertencia(this, "Ningún socio seleccionado", "Selecciona primero un socio de la tabla para eliminarlo.");
        } else {
            Socio socioSeleccionado = socios.get(fila);
            if (Avisos.confirmar(this, "Confirmar eliminación", "¿Estás seguro que quieres eliminar a " + socioSeleccionado.getNombreCompleto() + "?")) {
                socios.remove(fila);
                actualizarTabla();
                limpiarFormulario();
            }
        }
    }

    private void modificarSocio() {
        int fila = tablaSocios.getSelectedRow();
        if (fila == SIN_SELECCION) { // Si el user no ha seleccionado ninguna fila
            Avisos.mostrarAdvertencia(this, "Ningún socio seleccionado", "Selecciona primero un socio de la tabla.");
            return;
        }

        // Le pasamos la fila actual para que al comprobar duplicados se salte a sí mismo
        Socio actualizado = validarDatos(fila);
        if (actualizado != null) {
            socios.set(fila, actualizado);
            actualizarTabla();
            limpiarFormulario();
            Avisos.mostrarInfo(this, "Modificación completada", "Datos del socio actualizados.");
        }
    }

    private void darDeAlta() {
        // Al ser alta nueva pasamos SIN_SELECCION (-1) para que revise toda la lista entera
        Socio nuevoSocio = validarDatos(SIN_SELECCION);
        if (nuevoSocio != null) {
            socios.add(nuevoSocio);
            actualizarTabla();
            limpiarFormulario();
            Avisos.mostrarInfo(this, "Alta completada", "Socio dado de alta correctamente.");
        }
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtEdad.setText("");
        comboBoxCuota.setSelectedIndex(0);
        tablaSocios.clearSelection();
    }

    private void crearTabla() {
        String[] columnas = {"Nombre", "Apellidos", "Telefono", "Edad", "Tipo de Cuota"};

        // sobreescribimos el método isCellEditable para que no se pueda editar en la celda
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

    private void eventosTabla() {
        tablaSocios.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                // Sin esto, el evento saltaría al pulsar y al soltar el ratón.
                if (!e.getValueIsAdjusting()) {
                    int filaSeleccionada = tablaSocios.getSelectedRow();
                    if (filaSeleccionada != SIN_SELECCION) {
                        Socio socio = socios.get(filaSeleccionada);
                        txtNombre.setText(socio.getNombre());
                        txtApellidos.setText(socio.getApellidos());
                        txtTelefono.setText(socio.getTelefono());
                        txtEdad.setText(String.valueOf(socio.getEdad()));
                        comboBoxCuota.setSelectedItem(socio.getTipoCuota());
                    }
                }
            }
        });
    }

    private void actualizarTabla() {
        dlmModeloTabla.setRowCount(0); // borramos las filas visuales
        // con un foreach recorremos toda la lista de socios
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
            if (i != indiceIgnorado) { // saltamos el socio que estamos editando en ese momento
                Socio socio = socios.get(i);
                if (socio.getTelefono().equalsIgnoreCase(telefono) ||
                        socio.getNombreCompleto().equalsIgnoreCase(nombreCompleto)) {
                    return true;
                }
            }
        }
        return false;
    }

    private Socio validarDatos(int indiceIgnorado) {
        String nombre = txtNombre.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String edadTexto = txtEdad.getText().trim();
        String cuota = String.valueOf(comboBoxCuota.getSelectedItem());

        if (nombre.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() || edadTexto.isEmpty()) {
            Avisos.mostrarError(this, "Error de validación", "Todos los campos son obligatorios.");
            return null;
        }

        int edad = -1;
        try {
            edad = Integer.parseInt(edadTexto);
        } catch (NumberFormatException ex) {
            Avisos.mostrarError(this, "Edad no válida", "La edad debe ser un número entero.");
            return null;
        }

        if (edad <= 0) {
            Avisos.mostrarError(this, "Edad no válida", "La edad debe ser mayor que 0.");
            return null;
        }

        String nombreCompleto = nombre + " " + apellidos;
        if (existeDuplicado(telefono, nombreCompleto, indiceIgnorado)) {
            Avisos.mostrarError(this, "Socio duplicado", "Ya existe otro socio con ese teléfono o nombre completo.");
            return null;
        }

        return new Socio(nombre, apellidos, telefono, edad, cuota);
    }
}