package persistencia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import modelo.Habitacion;
import modelo.HabitacionDoble;
import modelo.HabitacionSencilla;
import modelo.HabitacionSuite;
import modelo.Reserva;

public class HotelDAOImpl implements HotelDAO {

    private static final Map<String, BiFunction<String, Integer, Habitacion>> FABRICA_HABITACIONES = Map.of(
        "SENCILLA", HabitacionSencilla::new,
        "DOBLE", HabitacionDoble::new,
        "SUITE", HabitacionSuite::new
    );

    private Habitacion reconstruirHabitacion(String numero, int piso, String tipo) {
        BiFunction<String, Integer, Habitacion> constructor = FABRICA_HABITACIONES.get(tipo.toUpperCase());
        if (constructor == null) {
            throw new IllegalArgumentException("Tipo de habitación desconocido en BD: " + tipo);
        }
        return constructor.apply(numero, piso);
    }

    @Override
    public void registrarHabitacion(Habitacion habitacion) throws SQLException {
        String sql = "INSERT INTO habitaciones (numero, piso, capacidad, tipo) VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, habitacion.getNumero());
            ps.setInt(2, habitacion.getPiso());
            ps.setInt(3, habitacion.getCapacidad());
            ps.setString(4, habitacion.getTipo());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Habitacion> listarHabitaciones() throws SQLException {
        String sql = "SELECT numero, piso, tipo FROM habitaciones ORDER BY numero ASC";
        List<Habitacion> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(reconstruirHabitacion(
                    rs.getString("numero"),
                    rs.getInt("piso"),
                    rs.getString("tipo")
                ));
            }
        }
        return lista;
    }

    @Override
    public List<Habitacion> consultarDisponibles(LocalDate entrada, LocalDate salida, int numPersonas) throws SQLException {
        String sql = """
            SELECT h.numero, h.piso, h.tipo
            FROM habitaciones h
            WHERE h.capacidad >= ?
              AND h.numero NOT IN (
                  SELECT r.numero_habitacion
                  FROM reservas r
                  WHERE ? < r.fecha_salida AND ? > r.fecha_entrada
              )
            ORDER BY h.numero ASC
            """;
        List<Habitacion> disponibles = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numPersonas);
            ps.setDate(2, Date.valueOf(entrada));
            ps.setDate(3, Date.valueOf(salida));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    disponibles.add(reconstruirHabitacion(
                        rs.getString("numero"),
                        rs.getInt("piso"),
                        rs.getString("tipo")
                    ));
                }
            }
        }
        return disponibles;
    }

    @Override
    public void registrarReserva(Reserva reserva) throws SQLException {
        String sql = """
            INSERT INTO reservas (numero_habitacion, huesped, fecha_entrada, fecha_salida, num_personas,
                                  desayuno, parqueadero, salida_tardia, consumo_minibar)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, reserva.getHabitacion().getNumero());
            ps.setString(2, reserva.getHuesped());
            ps.setDate(3, Date.valueOf(reserva.getFechaEntrada()));
            ps.setDate(4, Date.valueOf(reserva.getFechaSalida()));
            ps.setInt(5, reserva.getNumPersonas());
            ps.setBoolean(6, reserva.isDesayuno());
            ps.setBoolean(7, reserva.isParqueadero());
            ps.setBoolean(8, reserva.isSalidaTardia());
            ps.setDouble(9, reserva.getConsumoMinibar());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    reserva.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public void actualizarReserva(Reserva reserva) throws SQLException {
        String sql = """
            UPDATE reservas
            SET numero_habitacion = ?, huesped = ?, fecha_entrada = ?, fecha_salida = ?,
                num_personas = ?, desayuno = ?, parqueadero = ?, salida_tardia = ?, consumo_minibar = ?
            WHERE id = ?
            """;
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reserva.getHabitacion().getNumero());
            ps.setString(2, reserva.getHuesped());
            ps.setDate(3, Date.valueOf(reserva.getFechaEntrada()));
            ps.setDate(4, Date.valueOf(reserva.getFechaSalida()));
            ps.setInt(5, reserva.getNumPersonas());
            ps.setBoolean(6, reserva.isDesayuno());
            ps.setBoolean(7, reserva.isParqueadero());
            ps.setBoolean(8, reserva.isSalidaTardia());
            ps.setDouble(9, reserva.getConsumoMinibar());
            ps.setInt(10, reserva.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminarReserva(int idReserva) throws SQLException {
        String sql = "DELETE FROM reservas WHERE id = ?";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Reserva> listarReservas() throws SQLException {
        String sql = """
            SELECT r.id, r.huesped, r.fecha_entrada, r.fecha_salida, r.num_personas,
                   r.desayuno, r.parqueadero, r.salida_tardia, r.consumo_minibar,
                   h.numero, h.piso, h.tipo
            FROM reservas r
            INNER JOIN habitaciones h ON r.numero_habitacion = h.numero
            ORDER BY r.fecha_entrada ASC, r.id ASC
            """;
        List<Reserva> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Reserva> buscarReservasPorHuesped(String nombreHuesped) throws SQLException {
        String sql = """
            SELECT r.id, r.huesped, r.fecha_entrada, r.fecha_salida, r.num_personas,
                   r.desayuno, r.parqueadero, r.salida_tardia, r.consumo_minibar,
                   h.numero, h.piso, h.tipo
            FROM reservas r
            INNER JOIN habitaciones h ON r.numero_habitacion = h.numero
            WHERE LOWER(r.huesped) LIKE ?
            ORDER BY r.fecha_entrada ASC
            """;
        List<Reserva> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nombreHuesped.trim().toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReserva(rs));
                }
            }
        }
        return lista;
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        Habitacion hab = reconstruirHabitacion(
            rs.getString("numero"),
            rs.getInt("piso"),
            rs.getString("tipo")
        );
        return new Reserva(
            rs.getInt("id"),
            rs.getString("huesped"),
            hab,
            rs.getDate("fecha_entrada").toLocalDate(),
            rs.getDate("fecha_salida").toLocalDate(),
            rs.getInt("num_personas"),
            rs.getBoolean("desayuno"),
            rs.getBoolean("parqueadero"),
            rs.getBoolean("salida_tardia"),
            rs.getDouble("consumo_minibar")
        );
    }
}