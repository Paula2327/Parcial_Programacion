package patron;

import excepciones.CapacidadExcedidaException;
import excepciones.FechasInvalidasException;
import excepciones.HabitacionOcupadaException;
import java.time.LocalDate;
import java.util.List;
import modelo.Habitacion;
import modelo.Reserva;

public class ReservaBuilder {
    private Integer id;
    private String huesped;
    private Habitacion habitacion;
    private LocalDate fechaEntrada;
    private LocalDate fechaSalida;
    private int numPersonas;
    private boolean desayuno;
    private boolean parqueadero;
    private boolean salidaTardia;
    private double consumoMinibar;
    private List<Reserva> reservasExistentes = List.of();
    private Integer idReservaIgnoradaEnEdicion;

    public ReservaBuilder(String huesped, Habitacion habitacion, LocalDate fechaEntrada, LocalDate fechaSalida, int numPersonas) {
        this.huesped = huesped;
        this.habitacion = habitacion;
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.numPersonas = numPersonas;
    }

    public ReservaBuilder conId(Integer id) {
        this.id = id;
        return this;
    }

    public ReservaBuilder conDesayuno() {
        this.desayuno = true;
        return this;
    }

    public ReservaBuilder conParqueadero() {
        this.parqueadero = true;
        return this;
    }

    public ReservaBuilder conSalidaTardia() {
        this.salidaTardia = true;
        return this;
    }

    public ReservaBuilder conMinibar(double consumoMinibar) {
        this.consumoMinibar = consumoMinibar;
        return this;
    }

    public ReservaBuilder conReservasExistentes(List<Reserva> reservasExistentes) {
        this.reservasExistentes = reservasExistentes != null ? reservasExistentes : List.of();
        return this;
    }

    public ReservaBuilder ignorandoReservaId(Integer idReserva) {
        this.idReservaIgnoradaEnEdicion = idReserva;
        return this;
    }

    public Reserva build() throws FechasInvalidasException, CapacidadExcedidaException, HabitacionOcupadaException {
        if (huesped == null || huesped.isBlank()) {
            throw new IllegalArgumentException("El nombre del huésped es obligatorio.");
        }
        if (habitacion == null) {
            throw new IllegalArgumentException("La habitación es obligatoria.");
        }
        if (fechaEntrada == null || fechaSalida == null || !fechaSalida.isAfter(fechaEntrada)) {
            throw new FechasInvalidasException("La fecha de salida debe ser posterior a la fecha de entrada.");
        }
        if (numPersonas < 1 || numPersonas > habitacion.getCapacidad()) {
            throw new CapacidadExcedidaException(
                "El número de personas (" + numPersonas + ") debe estar entre 1 y " + habitacion.getCapacidad()
                + " para la habitación " + habitacion.getNumero() + "."
            );
        }
        if (consumoMinibar < 0) {
            throw new IllegalArgumentException("El consumo de minibar no puede ser negativo.");
        }
        if (consumoMinibar > 0 && !habitacion.admiteMinibar()) {
            throw new IllegalArgumentException("La habitación " + habitacion.getNumero() + " (" + habitacion.getTipo() + ") no dispone de minibar.");
        }

        for (Reserva existente : reservasExistentes) {
            if (idReservaIgnoradaEnEdicion != null && idReservaIgnoradaEnEdicion.equals(existente.getId())) {
                continue;
            }
            if (existente.getHabitacion().getNumero().equals(habitacion.getNumero())) {
                boolean seCruzan = fechaEntrada.isBefore(existente.getFechaSalida()) && fechaSalida.isAfter(existente.getFechaEntrada());
                if (seCruzan) {
                    throw new HabitacionOcupadaException(
                        "La habitación " + habitacion.getNumero() + " ya está ocupada entre "
                        + existente.getFechaEntrada() + " y " + existente.getFechaSalida() + "."
                    );
                }
            }
        }

        return new Reserva(
            id,
            huesped.trim(),
            habitacion,
            fechaEntrada,
            fechaSalida,
            numPersonas,
            desayuno,
            parqueadero,
            salidaTardia,
            consumoMinibar
        );
    }
}