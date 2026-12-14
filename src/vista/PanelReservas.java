package vista;

import modelo.Actividad;
import modelo.Reserva;
import modelo.Socio;
import utils.Avisos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class PanelReservas extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] DIAS_SEMANA = {
            "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado", "Domingo"
    };
    private static final int SIN_SELECCION = -1;

    private final List<Socio> socios;
    private final List<Actividad> actividades;
    private final List<Reserva> reservas;

    private JComboBox<Socio> comboSocio;
    private JComboBox<Actividad> comboActividad;
    private JComboBox<String> comboDia;
    private JTextField txtPlazas;
    private JLabel lblAforoLibre;

    private JButton btnReservar;
    private JButton btnCancelar;
    private JButton btnLimpiar;

    private JTable tablaReservas;
    private DefaultTableModel dlmModeloTabla;

    public PanelReservas(List<Socio> listaSocios, List<Actividad> listaActividades, List<Reserva> listaReservas) {
        this.socios = listaSocios;
        this.actividades = listaActividades;
        this.reservas = listaReservas;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        crearFormulario();
        crearTabla();
        cargarComboSocios();
        actualizarInfoAforo();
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
        panelCampos.setBorder(BorderFactory.createTitledBorder("Datos de la reserva"));

        // Metemos los objetos Socio y Actividad directamente en el JComboBox (pinta su toString())
        // para pillar luego el objeto entero sin tener que ir buscándolo por nombre
        comboSocio = new JComboBox<>();
        comboActividad = new JComboBox<>(actividades.toArray(new Actividad[0]));
        comboDia = new JComboBox<>(DIAS_SEMANA);
        txtPlazas = new JTextField("1");
        lblAforoLibre = new JLabel("-");
        lblAforoLibre.setFont(new Font("Arial", Font.BOLD, 12));

        // Cuando cambiamos de actividad o de dia recalculamos el aforo disponible
        ActionListener listenerAforo = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarInfoAforo();
            }
        };
        comboActividad.addActionListener(listenerAforo);
        comboDia.addActionListener(listenerAforo);

        panelCampos.add(new JLabel("Socio:"));
        panelCampos.add(comboSocio);
        panelCampos.add(new JLabel("Actividad:"));
        panelCampos.add(comboActividad);
        panelCampos.add(new JLabel("Dia de la semana:"));
        panelCampos.add(comboDia);
        panelCampos.add(new JLabel("Numero de plazas:"));
        panelCampos.add(txtPlazas);
        panelCampos.add(new JLabel("Aforo disponible:"));
        panelCampos.add(lblAforoLibre);

        return panelCampos;
    }

    private JPanel crearPanelBotones() {
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));

        btnReservar = new JButton("Confirmar Reserva");
        btnCancelar = new JButton("Cancelar Reserva");
        btnLimpiar = new JButton("Limpiar Campos");

        btnReservar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hacerReserva();
            }
        });

        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelarReserva();
            }
        });

        btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFormulario();
            }
        });

        panelBotones.add(btnReservar);
        panelBotones.add(btnCancelar);
        panelBotones.add(btnLimpiar);

        return panelBotones;
    }

    private void hacerReserva() {
        Socio socio = (Socio) comboSocio.getSelectedItem();
        if (socio == null) {
            Avisos.mostrarAdvertencia(this, "Sin socios", "Primero tienes que dar de alta algun socio en la primera pestaña.");
            return;
        }

        Actividad actividad = (Actividad) comboActividad.getSelectedItem();
        String dia = String.valueOf(comboDia.getSelectedItem());
        String plazasTexto = txtPlazas.getText().trim();

        if (plazasTexto.isEmpty()) {
            Avisos.mostrarError(this, "Error de validacion", "Introduce el numero de plazas que quieres reservar.");
            return;
        }

        int plazas = -1;
        try {
            plazas = Integer.parseInt(plazasTexto);
        } catch (NumberFormatException ex) {
            Avisos.mostrarError(this, "Plazas no validas", "El numero de plazas debe ser un numero entero.");
            return;
        }

        if (plazas <= 0) {
            Avisos.mostrarError(this, "Plazas no validas", "Tienes que reservar al menos 1 plaza.");
            return;
        }

        // Comprobamos que no nos pasemos del aforo maximo de la clase para ese dia
        int ocupadas = calcularPlazasOcupadas(actividad, dia);
        int disponibles = actividad.getAforoMaximo() - ocupadas;

        if (plazas > disponibles) {
            Avisos.mostrarError(this, "Aforo completo",
                    "No quedan suficientes plazas para " + actividad.getNombre() + " el " + dia + ".\n" +
                            "Plazas libres: " + disponibles + " de " + actividad.getAforoMaximo() + ".");
            return;
        }

        if (Avisos.confirmar(this, "Confirmar reserva",
                "¿Reservar " + plazas + " plaza(s) para " + socio.getNombreCompleto() +
                        " en " + actividad.getNombre() + " el " + dia + "?")) {
            reservas.add(new Reserva(socio, actividad, dia, plazas));
            actualizarTabla();
            actualizarInfoAforo();
            limpiarFormulario();
            Avisos.mostrarInfo(this, "Reserva completada", "La reserva se ha registrado correctamente.");
        }
    }

    private void cancelarReserva() {
        int fila = tablaReservas.getSelectedRow();
        if (fila == SIN_SELECCION) { // Si no hay ninguna fila marcada
            Avisos.mostrarAdvertencia(this, "Ninguna reserva seleccionada", "Selecciona primero una reserva de la tabla para cancelarla.");
        } else {
            // Como no ordenamos ni filtramos la tabla, la posición de la fila coincide tal cual con el índice del ArrayList
            Reserva reservaSeleccionada = reservas.get(fila);
            if (Avisos.confirmar(this, "Confirmar cancelacion",
                    "¿Seguro que quieres cancelar la reserva de " + reservaSeleccionada.getSocio().getNombreCompleto() +
                            " en " + reservaSeleccionada.getActividad().getNombre() + "?")) {
                reservas.remove(fila);
                actualizarTabla();
                actualizarInfoAforo();
            }
        }
    }

    private void limpiarFormulario() {
        if (comboSocio.getItemCount() > 0) {
            comboSocio.setSelectedIndex(0);
        }
        if (comboActividad.getItemCount() > 0) {
            comboActividad.setSelectedIndex(0);
        }
        comboDia.setSelectedIndex(0);
        txtPlazas.setText("1");
        tablaReservas.clearSelection();
    }

    private void crearTabla() {
        String[] columnas = {"Socio", "Actividad", "Dia", "Plazas", "Aforo Maximo"};

        dlmModeloTabla = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaReservas = new JTable(dlmModeloTabla);
        tablaReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tablaReservas);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Reservas registradas"));

        add(scrollPane, BorderLayout.CENTER);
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

    private void actualizarInfoAforo() {
        Actividad actividad = (Actividad) comboActividad.getSelectedItem();
        String dia = String.valueOf(comboDia.getSelectedItem());
        if (actividad != null) {
            int ocupadas = calcularPlazasOcupadas(actividad, dia);
            int libres = actividad.getAforoMaximo() - ocupadas;
            lblAforoLibre.setText(libres + " plazas libres (" + ocupadas + "/" + actividad.getAforoMaximo() + " ocupadas)");
        }
    }

    private void actualizarTabla() {
        dlmModeloTabla.setRowCount(0);
        for (Reserva r : reservas) {
            dlmModeloTabla.addRow(new Object[]{
                    r.getSocio().getNombreCompleto(),
                    r.getActividad().getNombre(),
                    r.getDiaSemana(),
                    r.getPlazas(),
                    r.getActividad().getAforoMaximo()
            });
        }
    }

    // Refrescamos el desplegable por si se han dado de alta o borrado socios en la otra pestaña,
    // guardando antes el que estaba seleccionado para no perderlo al recargar
    public void cargarComboSocios() {
        Socio seleccionado = (Socio) comboSocio.getSelectedItem();
        comboSocio.removeAllItems();
        for (Socio s : socios) {
            comboSocio.addItem(s);
        }
        if (seleccionado != null) {
            comboSocio.setSelectedItem(seleccionado);
        }
    }
}