package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class HabitacionSencilla extends Habitacion {
    private static final double TARIFA_NOCHE = 120_000.0;

    public HabitacionSencilla(String numero, int piso) {
        super(numero, piso, 1);
    }

    @Override
    public String getTipo() {
        return "SENCILLA";
    }

    @Override
    public double calcularAlojamiento(LocalDate entrada, LocalDate salida, int numPersonas) {
        long noches = ChronoUnit.DAYS.between(entrada, salida);
        double total = 0.0;
        for (int i = 0; i < noches; i++) {
            LocalDate noche = entrada.plusDays(i);
            total += aplicarTemporadaAltaSiCorresponde(noche, TARIFA_NOCHE);
        }
        return total;
    }
}