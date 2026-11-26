package persistencia;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import modelo.Habitacion;
import modelo.Reserva;

public interface HotelDAO {
    void registrarHabitacion(Habitacion habitacion) throws SQLException;
    List<Habitacion> listarHabitaciones() throws SQLException;
    List<Habitacion> consultarDisponibles(LocalDate entrada, LocalDate salida, int numPersonas) throws SQLException;

    void registrarReserva(Reserva reserva) throws SQLException;
    void actualizarReserva(Reserva reserva) throws SQLException;
    void eliminarReserva(int idReserva) throws SQLException;
    List<Reserva> listarReservas() throws SQLException;
    List<Reserva> buscarReservasPorHuesped(String nombreHuesped) throws SQLException;
}