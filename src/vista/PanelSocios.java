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
        inicializarTabla();
        configSeleccionTabla();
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
        btnAlta.addActionListener(e -> darDeAlta());
        btnModificar.addActionListener(e -> modificarSocio());
        btnEliminar.addActionListener(e -> eliminarSocio());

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

    private void eliminarSocio() {
        int fila = tablaSocios.getSelectedRow();
        if (fila == -1) { // Si no ha seleccionado ninguna tabla
            JOptionPane.showMessageDialog(this,
                    "Selecciona primero un socio de la tabla para eliminarlo.",
                    "Ningún socio seleccionado",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Socio socioSeleccionado = socios.get(fila);
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro que quieres eliminar a " + socioSeleccionado.getNombreCompleto() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            socios.remove(fila);
            actualizarTabla();
            limpiarFormulario();
        }
    }

    private void modificarSocio() {
        int fila = tablaSocios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona primero un socio de la tabla para modificarlo.",
                    "Ningún socio seleccionado",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String nombre = txtNombre.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String edadTexto = txtEdad.getText().trim();
        Object selectedItem = comboBoxCuota.getSelectedItem(); // objeto para que no se queje
        assert selectedItem != null;
        String cuota = selectedItem.toString();

        if (nombre.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() || edadTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Todos los campos son obligatorios.",
                    "Error de validación",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int edad;
        try {
            edad = Integer.parseInt(edadTexto);
            if (edad <= 0) {
                JOptionPane.showMessageDialog(this, "La edad tiene que ser mayor que 0");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "La edad debe ser un número entero mayor que 0.",
                    "Edad no válida",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // fila pasará a ser el indiceIgnorado para que así pueda tener sus propios datos
        String nombreCompleto = nombre + " " + apellidos;
        if (existeDuplicado(telefono, nombreCompleto, fila)) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe otro socio con ese teléfono o nombre completo.",
                    "Socio duplicado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // actualizamos el objeto socio que tenemos en la lista
        Socio socioEditado = socios.get(fila);
        socioEditado.setNombre(nombre);
        socioEditado.setApellidos(apellidos);
        socioEditado.setTelefono(telefono);
        socioEditado.setEdad(edad);
        socioEditado.setTipoCuota(cuota);

        actualizarTabla();
        limpiarFormulario();

        JOptionPane.showMessageDialog(this,
                "Datos del socio actualizados.",
                "Modificación completada",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void darDeAlta() {
        String nombre = txtNombre.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String edadTexto = txtEdad.getText().trim();
        Object selectedItem = comboBoxCuota.getSelectedItem(); // asignamos el combobox como un objeto porque si no nos llora el inteliij
        assert selectedItem != null;
        String cuota = selectedItem.toString();


        // Primero de eveyrthing, (no ponemos la palabra en español porque salta error al compilar) validamos si hay campos
        if (nombre.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() || edadTexto.isEmpty()) { // si el usuario no rellena uno de los campos salta el trigger
            JOptionPane.showMessageDialog(this,
                    "Rellenar todos los campos es obligatorio.",
                    "Error de validación",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Ahora validamos que la edad sea un número y que esté en positiva, no va a tener la persona años negativos xd
        int edad;
        try {
            edad = Integer.parseInt(edadTexto); // Parseamos como un int el String
            if (edad <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "La edad debe ser un número entero mayor que 0.",
                    "Edad no válida",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Luego comprobamos los duplicados, ponemos -1 para que no ignore ningún indice de nuestros datos
        String nombreCompleto = nombre + " " + apellidos;
        if (existeDuplicado(telefono, nombreCompleto, -1)) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe un socio con ese teléfono o nombre completo, introduzca otro, por favor",
                    "Socio duplicado",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Guardamos los datos, refrescamos la tabla, y luego la limpiamos
        socios.add(new Socio(nombre, apellidos, telefono, edad, cuota));
        actualizarTabla();
        limpiarFormulario();

        JOptionPane.showMessageDialog(this,
                "Socio dado de alta correctamente.",
                "Alta completada",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtEdad.setText("");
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

    private void actualizarTabla() {
        dlmModeloTabla.setRowCount(0); // borramos las filas visuales
        // con un foreach recorremos toda la tabla de socios
        for (Socio s : socios) {
            dlmModeloTabla.addRow(new Object[]{
                    s.getNombre(),
                    s.getApellidos(),
                    s.getTelefono(),
                    s.getEdad(),
                    s.getTipoCuota()
            });
        }
    }
    private boolean existeDuplicado(String telefono, String nombreCompleto, int indiceIgnorado) {
        for (int i = 0; i < socios.size(); i++) {
            if (i == indiceIgnorado) { // cuando modifiquemos comprobamos si estamos en la posición del socio que estamos editando para, así, poder saltarlo
                continue;
            }
            Socio s = socios.get(i);
            if (s.getTelefono().equalsIgnoreCase(telefono) || s.getNombreCompleto().equalsIgnoreCase(nombreCompleto)) {
                return true;
            }
        }
        return false;
    }


}
