package vista;

import excepciones.CapacidadExcedidaException;
import excepciones.FechasInvalidasException;
import excepciones.HabitacionOcupadaException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import modelo.Habitacion;
import modelo.HabitacionDoble;
import modelo.HabitacionSencilla;
import modelo.HabitacionSuite;
import modelo.Reserva;
import patron.ReservaBuilder;
import persistencia.HotelDAO;
import persistencia.HotelDAOImpl;

public class HotelLibreApp extends JFrame {
    private final HotelDAO dao = new HotelDAOImpl();
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.of("es", "CO"));

    private static final Map<String, BiFunction<String, Integer, Habitacion>> FABRICA_HAB = Map.of(
        "SENCILLA", HabitacionSencilla::new,
        "DOBLE", HabitacionDoble::new,
        "SUITE", HabitacionSuite::new
    );

    // Componentes Habitaciones
    private JTextField txtNumHab, txtPisoHab;
    private JComboBox<String> cmbTipoHab;
    private DefaultTableModel modeloTablaHab;

    // Componentes Reservas
    private JTextField txtIdReserva, txtHuesped, txtEntrada, txtSalida, txtPersonas, txtMinibar, txtBuscarHuesped;
    private JComboBox<Habitacion> cmbHabitacionReserva;
    private JCheckBox chkDesayuno, chkParqueadero, chkSalidaTardia;
    private JLabel lblTotalEstimado, lblIngresosTotales;
    private DefaultTableModel modeloTablaReservas;
    private JTable tablaReservas;

    // Componentes Disponibilidad
    private JTextField txtDispEntrada, txtDispSalida, txtDispPersonas;
    private DefaultTableModel modeloTablaDisp;

    public HotelLibreApp() {
        setTitle("HotelLibre - Gestión de Habitaciones y Reservas");
        setSize(1020, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Reservas y Facturación", crearPanelReservas());
        pestanas.addTab("Habitaciones", crearPanelHabitaciones());
        pestanas.addTab("Consultar Disponibilidad", crearPanelDisponibilidad());

        add(pestanas);
        cargarDatosIniciales();
    }

    private JPanel crearPanelHabitaciones() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        form.setBorder(BorderFactory.createTitledBorder("Registrar Nueva Habitación"));

        txtNumHab = new JTextField(6);
        txtPisoHab = new JTextField(4);
        cmbTipoHab = new JComboBox<>(new String[]{"SENCILLA", "DOBLE", "SUITE"});
        JButton btnGuardarHab = new JButton("Registrar Habitación");

        form.add(new JLabel("Número (3 dígitos):"));
        form.add(txtNumHab);
        form.add(new JLabel("Piso:"));
        form.add(txtPisoHab);
        form.add(new JLabel("Tipo:"));
        form.add(cmbTipoHab);
        form.add(btnGuardarHab);

        modeloTablaHab = new DefaultTableModel(new String[]{"Número", "Piso", "Tipo", "Capacidad Máx.", "Minibar"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tablaHab = new JTable(modeloTablaHab);

        btnGuardarHab.addActionListener(e -> registrarHabitacion());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaHab), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelReservas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos de la Reserva"));

        txtIdReserva = new JTextField();
        txtIdReserva.setEditable(false);
        txtHuesped = new JTextField();
        cmbHabitacionReserva = new JComboBox<>();
        txtEntrada = new JTextField("2026-12-15");
        txtSalida = new JTextField("2026-12-18");
        txtPersonas = new JTextField("1");
        txtMinibar = new JTextField("0");

        chkDesayuno = new JCheckBox("Desayuno ($25.000/pers/noche)");
        chkParqueadero = new JCheckBox("Parqueadero ($15.000/noche)");
        chkSalidaTardia = new JCheckBox("Salida tardía ($50.000)");
        lblTotalEstimado = new JLabel("Total: $0");

        form.add(new JLabel("ID (edición):"));
        form.add(txtIdReserva);
        form.add(new JLabel("Huésped:"));
        form.add(txtHuesped);

        form.add(new JLabel("Habitación:"));
        form.add(cmbHabitacionReserva);
        form.add(new JLabel("Personas:"));
        form.add(txtPersonas);

        form.add(new JLabel("Entrada (AAAA-MM-DD):"));
        form.add(txtEntrada);
        form.add(new JLabel("Salida (AAAA-MM-DD):"));
        form.add(txtSalida);

        form.add(new JLabel("Consumo Minibar (sin IVA):"));
        form.add(txtMinibar);
        form.add(chkDesayuno);
        form.add(chkParqueadero);

        JPanel panelOpcionesYBotones = new JPanel(new BorderLayout());
        JPanel panelChecks = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelChecks.add(chkSalidaTardia);
        panelChecks.add(lblTotalEstimado);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCalcular = new JButton("Previsualizar Total");
        JButton btnCrear = new JButton("Crear Reserva");
        JButton btnActualizar = new JButton("Actualizar Seleccionada");
        JButton btnEliminar = new JButton("Eliminar Seleccionada");
        JButton btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnCalcular);
        panelBotones.add(btnCrear);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        panelOpcionesYBotones.add(panelChecks, BorderLayout.NORTH);
        panelOpcionesYBotones.add(panelBotones, BorderLayout.SOUTH);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(panelOpcionesYBotones, BorderLayout.SOUTH);

        // Tabla de reservas + búsqueda
        JPanel centro = new JPanel(new BorderLayout(5, 5));
        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtBuscarHuesped = new JTextField(18);
        JButton btnBuscar = new JButton("Buscar Huésped");
        JButton btnVerTodas = new JButton("Ver Todas");
        lblIngresosTotales = new JLabel("Ingresos Totales: $0");

        barraBusqueda.add(new JLabel("Buscar por huésped:"));
        barraBusqueda.add(txtBuscarHuesped);
        barraBusqueda.add(btnBuscar);
        barraBusqueda.add(btnVerTodas);
        barraBusqueda.add(lblIngresosTotales);

        modeloTablaReservas = new DefaultTableModel(
            new String[]{"ID", "Huésped", "Hab.", "Tipo", "Entrada", "Salida", "Pers.", "Alojamiento", "Opcionales", "Minibar+IVA", "Total"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaReservas = new JTable(modeloTablaReservas);
        tablaReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        centro.add(barraBusqueda, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaReservas), BorderLayout.CENTER);

        // Eventos
        cmbHabitacionReserva.addActionListener(e -> actualizarEstadoMinibar());
        btnCalcular.addActionListener(e -> previsualizarReserva());
        btnCrear.addActionListener(e -> guardarReserva(false));
        btnActualizar.addActionListener(e -> guardarReserva(true));
        btnEliminar.addActionListener(e -> eliminarReservaSeleccionada());
        btnLimpiar.addActionListener(e -> limpiarFormularioReserva());
        btnBuscar.addActionListener(e -> buscarReservasPorHuesped());
        btnVerTodas.addActionListener(e -> refrescarReservas());

        tablaReservas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarReservaSeleccionadaEnFormulario();
            }
        });

        panel.add(norte, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelDisponibilidad() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtros.setBorder(BorderFactory.createTitledBorder("Buscar Habitaciones Disponibles"));

        txtDispEntrada = new JTextField("2026-12-15", 10);
        txtDispSalida = new JTextField("2026-12-18", 10);
        txtDispPersonas = new JTextField("2", 4);
        JButton btnConsultar = new JButton("Consultar Disponibilidad");

        filtros.add(new JLabel("Entrada (AAAA-MM-DD):"));
        filtros.add(txtDispEntrada);
        filtros.add(new JLabel("Salida (AAAA-MM-DD):"));
        filtros.add(txtDispSalida);
        filtros.add(new JLabel("Personas:"));
        filtros.add(txtDispPersonas);
        filtros.add(btnConsultar);

        modeloTablaDisp = new DefaultTableModel(new String[]{"Número", "Piso", "Tipo", "Capacidad", "Minibar"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tablaDisp = new JTable(modeloTablaDisp);

        btnConsultar.addActionListener(e -> consultarDisponibilidad());

        panel.add(filtros, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaDisp), BorderLayout.CENTER);
        return panel;
    }

    private void cargarDatosIniciales() {
        refrescarHabitaciones();
        refrescarReservas();
        actualizarEstadoMinibar();
    }

    private void actualizarEstadoMinibar() {
        Habitacion hab = (Habitacion) cmbHabitacionReserva.getSelectedItem();
        boolean habilitado = hab != null && hab.admiteMinibar();
        txtMinibar.setEnabled(habilitado);
        if (!habilitado) {
            txtMinibar.setText("0");
        }
    }

    private void registrarHabitacion() {
        try {
            String numero = txtNumHab.getText().trim();
            int piso = Integer.parseInt(txtPisoHab.getText().trim());
            String tipo = (String) cmbTipoHab.getSelectedItem();

            Habitacion nueva = FABRICA_HAB.get(tipo).apply(numero, piso);
            dao.registrarHabitacion(nueva);

            JOptionPane.showMessageDialog(this, "Habitación " + numero + " registrada correctamente.");
            txtNumHab.setText("");
            txtPisoHab.setText("");
            refrescarHabitaciones();
        } catch (NumberFormatException ex) {
            mostrarError("El piso debe ser un número entero.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al registrar habitación: " + ex.getMessage());
        }
    }

    private Reserva construirReservaDesdeFormulario(Integer idEdicion, List<Reserva> existentes)
            throws FechasInvalidasException, CapacidadExcedidaException, HabitacionOcupadaException {
        String huesped = txtHuesped.getText();
        Habitacion hab = (Habitacion) cmbHabitacionReserva.getSelectedItem();
        LocalDate entrada = LocalDate.parse(txtEntrada.getText().trim());
        LocalDate salida = LocalDate.parse(txtSalida.getText().trim());
        int personas = Integer.parseInt(txtPersonas.getText().trim());
        double minibar = txtMinibar.isEnabled() ? Double.parseDouble(txtMinibar.getText().trim()) : 0.0;

        ReservaBuilder builder = new ReservaBuilder(huesped, hab, entrada, salida, personas)
            .conId(idEdicion)
            .conReservasExistentes(existentes)
            .ignorandoReservaId(idEdicion);

        if (chkDesayuno.isSelected()) builder.conDesayuno();
        if (chkParqueadero.isSelected()) builder.conParqueadero();
        if (chkSalidaTardia.isSelected()) builder.conSalidaTardia();
        if (minibar > 0) builder.conMinibar(minibar);

        return builder.build();
    }

    private void previsualizarReserva() {
        try {
            Reserva r = construirReservaDesdeFormulario(null, List.of());
            lblTotalEstimado.setText(
                "Aloj: " + moneda.format(r.calcularAlojamiento())
                + " | Opc: " + moneda.format(r.calcularOpcionales())
                + " | Minibar: " + moneda.format(r.calcularMinibarConIva())
                + " | TOTAL: " + moneda.format(r.calcularTotal())
            );
        } catch (DateTimeParseException ex) {
            mostrarError("Formato de fecha inválido. Usa AAAA-MM-DD.");
        } catch (NumberFormatException ex) {
            mostrarError("Personas y minibar deben ser valores numéricos válidos.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void guardarReserva(boolean esActualizacion) {
        try {
            Integer idEdicion = null;
            if (esActualizacion) {
                if (txtIdReserva.getText().isBlank()) {
                    mostrarError("Selecciona primero una reserva de la tabla para actualizarla.");
                    return;
                }
                idEdicion = Integer.parseInt(txtIdReserva.getText().trim());
            }

            List<Reserva> existentes = dao.listarReservas();
            Reserva reserva = construirReservaDesdeFormulario(idEdicion, existentes);

            if (esActualizacion) {
                dao.actualizarReserva(reserva);
                JOptionPane.showMessageDialog(this, "Reserva #" + idEdicion + " actualizada. Total: " + moneda.format(reserva.calcularTotal()));
            } else {
                dao.registrarReserva(reserva);
                JOptionPane.showMessageDialog(this, "Reserva creada con ID #" + reserva.getId() + ". Total: " + moneda.format(reserva.calcularTotal()));
            }

            limpiarFormularioReserva();
            refrescarReservas();
        } catch (DateTimeParseException ex) {
            mostrarError("Formato de fecha inválido. Usa AAAA-MM-DD.");
        } catch (NumberFormatException ex) {
            mostrarError("Personas y minibar deben ser valores numéricos válidos.");
        } catch (FechasInvalidasException | CapacidadExcedidaException | HabitacionOcupadaException | IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al guardar la reserva: " + ex.getMessage());
        }
    }

    private void eliminarReservaSeleccionada() {
        int fila = tablaReservas.getSelectedRow();
        if (fila == -1) {
            mostrarError("Selecciona una reserva en la tabla para eliminarla.");
            return;
        }
        int idReserva = (int) modeloTablaReservas.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar la reserva #" + idReserva + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.eliminarReserva(idReserva);
                limpiarFormularioReserva();
                refrescarReservas();
            } catch (SQLException ex) {
                mostrarError("Error al eliminar reserva: " + ex.getMessage());
            }
        }
    }

    private void cargarReservaSeleccionadaEnFormulario() {
        int fila = tablaReservas.getSelectedRow();
        if (fila == -1) return;

        int idReserva = (int) modeloTablaReservas.getValueAt(fila, 0);
        try {
            for (Reserva r : dao.listarReservas()) {
                if (r.getId() == idReserva) {
                    txtIdReserva.setText(String.valueOf(r.getId()));
                    txtHuesped.setText(r.getHuesped());
                    txtEntrada.setText(r.getFechaEntrada().toString());
                    txtSalida.setText(r.getFechaSalida().toString());
                    txtPersonas.setText(String.valueOf(r.getNumPersonas()));
                    chkDesayuno.setSelected(r.isDesayuno());
                    chkParqueadero.setSelected(r.isParqueadero());
                    chkSalidaTardia.setSelected(r.isSalidaTardia());

                    for (int i = 0; i < cmbHabitacionReserva.getItemCount(); i++) {
                        if (cmbHabitacionReserva.getItemAt(i).getNumero().equals(r.getHabitacion().getNumero())) {
                            cmbHabitacionReserva.setSelectedIndex(i);
                            break;
                        }
                    }
                    actualizarEstadoMinibar();
                    txtMinibar.setText(String.valueOf(r.getConsumoMinibar()));
                    lblTotalEstimado.setText("Total: " + moneda.format(r.calcularTotal()));
                    break;
                }
            }
        } catch (SQLException ex) {
            mostrarError("No se pudo cargar la reserva seleccionada: " + ex.getMessage());
        }
    }

    private void limpiarFormularioReserva() {
        txtIdReserva.setText("");
        txtHuesped.setText("");
        txtPersonas.setText("1");
        txtMinibar.setText("0");
        chkDesayuno.setSelected(false);
        chkParqueadero.setSelected(false);
        chkSalidaTardia.setSelected(false);
        lblTotalEstimado.setText("Total: $0");
        tablaReservas.clearSelection();
    }

    private void refrescarHabitaciones() {
        try {
            List<Habitacion> lista = dao.listarHabitaciones();
            modeloTablaHab.setRowCount(0);
            cmbHabitacionReserva.removeAllItems();
            for (Habitacion h : lista) {
                modeloTablaHab.addRow(new Object[]{
                    h.getNumero(), h.getPiso(), h.getTipo(), h.getCapacidad(), h.admiteMinibar() ? "Sí" : "No"
                });
                cmbHabitacionReserva.addItem(h);
            }
        } catch (SQLException ex) {
            mostrarError("No se pudieron cargar las habitaciones (revisa MySQL): " + ex.getMessage());
        }
    }

    private void refrescarReservas() {
        try {
            llenarTablaReservas(dao.listarReservas());
        } catch (SQLException ex) {
            mostrarError("No se pudieron cargar las reservas (revisa MySQL): " + ex.getMessage());
        }
    }

    private void buscarReservasPorHuesped() {
        try {
            llenarTablaReservas(dao.buscarReservasPorHuesped(txtBuscarHuesped.getText()));
        } catch (SQLException ex) {
            mostrarError("Error al buscar reservas: " + ex.getMessage());
        }
    }

    private void llenarTablaReservas(List<Reserva> reservas) {
        modeloTablaReservas.setRowCount(0);
        double ingresos = 0.0;
        for (Reserva r : reservas) {
            double total = r.calcularTotal();
            ingresos += total;
            modeloTablaReservas.addRow(new Object[]{
                r.getId(),
                r.getHuesped(),
                r.getHabitacion().getNumero(),
                r.getHabitacion().getTipo(),
                r.getFechaEntrada(),
                r.getFechaSalida(),
                r.getNumPersonas(),
                moneda.format(r.calcularAlojamiento()),
                moneda.format(r.calcularOpcionales()),
                moneda.format(r.calcularMinibarConIva()),
                moneda.format(total)
            });
        }
        lblIngresosTotales.setText("Ingresos Totales: " + moneda.format(ingresos));
    }

    private void consultarDisponibilidad() {
        try {
            LocalDate entrada = LocalDate.parse(txtDispEntrada.getText().trim());
            LocalDate salida = LocalDate.parse(txtDispSalida.getText().trim());
            if (!salida.isAfter(entrada)) {
                throw new FechasInvalidasException("La fecha de salida debe ser posterior a la entrada.");
            }
            int personas = Integer.parseInt(txtDispPersonas.getText().trim());
            if (personas < 1) {
                throw new IllegalArgumentException("El número de personas debe ser al menos 1.");
            }

            List<Habitacion> disponibles = dao.consultarDisponibles(entrada, salida, personas);
            modeloTablaDisp.setRowCount(0);
            for (Habitacion h : disponibles) {
                modeloTablaDisp.addRow(new Object[]{
                    h.getNumero(), h.getPiso(), h.getTipo(), h.getCapacidad(), h.admiteMinibar() ? "Sí" : "No"
                });
            }
        } catch (DateTimeParseException ex) {
            mostrarError("Formato de fecha inválido. Usa AAAA-MM-DD.");
        } catch (NumberFormatException ex) {
            mostrarError("El número de personas debe ser un entero.");
        } catch (FechasInvalidasException | IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error al consultar disponibilidad: " + ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación / Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelLibreApp().setVisible(true));
    }
}