package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reserva {
    private static final double PRECIO_DESAYUNO_PERSONA_NOCHE = 25_000.0;
    private static final double PRECIO_PARQUEADERO_NOCHE = 15_000.0;
    private static final double PRECIO_SALIDA_TARDIA = 50_000.0;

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

    public Reserva(
            Integer id,
            String huesped,
            Habitacion habitacion,
            LocalDate fechaEntrada,
            LocalDate fechaSalida,
            int numPersonas,
            boolean desayuno,
            boolean parqueadero,
            boolean salidaTardia,
            double consumoMinibar
    ) {
        this.id = id;
        this.huesped = huesped;
        this.habitacion = habitacion;
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.numPersonas = numPersonas;
        this.desayuno = desayuno;
        this.parqueadero = parqueadero;
        this.salidaTardia = salidaTardia;
        this.consumoMinibar = consumoMinibar;
    }

    public long getNoches() {
        return ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
    }

    public double calcularAlojamiento() {
        return habitacion.calcularAlojamiento(fechaEntrada, fechaSalida, numPersonas);
    }

    public double calcularOpcionales() {
        long noches = getNoches();
        double totalOpcionales = 0.0;
        if (desayuno) {
            totalOpcionales += PRECIO_DESAYUNO_PERSONA_NOCHE * numPersonas * noches;
        }
        if (parqueadero) {
            totalOpcionales += PRECIO_PARQUEADERO_NOCHE * noches;
        }
        if (salidaTardia) {
            totalOpcionales += PRECIO_SALIDA_TARDIA;
        }
        return totalOpcionales;
    }

    public double calcularMinibarConIva() {
        return habitacion.aplicarMinibar(consumoMinibar);
    }

    public double calcularTotal() {
        return calcularAlojamiento() + calcularOpcionales() + calcularMinibarConIva();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getHuesped() { return huesped; }
    public Habitacion getHabitacion() { return habitacion; }
    public LocalDate getFechaEntrada() { return fechaEntrada; }
    public LocalDate getFechaSalida() { return fechaSalida; }
    public int getNumPersonas() { return numPersonas; }
    public boolean isDesayuno() { return desayuno; }
    public boolean isParqueadero() { return parqueadero; }
    public boolean isSalidaTardia() { return salidaTardia; }
    public double getConsumoMinibar() { return consumoMinibar; }
}