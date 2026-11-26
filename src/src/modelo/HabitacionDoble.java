package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class HabitacionDoble extends Habitacion implements ConMinibar {
    private static final double TARIFA_BASE_NOCHE = 180_000.0;
    private static final double RECARGO_TERCERA_PERSONA = 40_000.0;
    private static final double IVA_MINIBAR = 0.19;

    public HabitacionDoble(String numero, int piso) {
        super(numero, piso, 3);
    }

    @Override
    public String getTipo() {
        return "DOBLE";
    }

    @Override
    public double calcularAlojamiento(LocalDate entrada, LocalDate salida, int numPersonas) {
        long noches = ChronoUnit.DAYS.between(entrada, salida);
        double tarifaPorNoche = TARIFA_BASE_NOCHE + (numPersonas >= 3 ? RECARGO_TERCERA_PERSONA : 0.0);
        double total = 0.0;
        for (int i = 0; i < noches; i++) {
            LocalDate noche = entrada.plusDays(i);
            total += aplicarTemporadaAltaSiCorresponde(noche, tarifaPorNoche);
        }
        return total;
    }

    @Override
    public boolean admiteMinibar() {
        return true;
    }

    @Override
    public double aplicarMinibar(double consumoBase) {
        return calcularTotalMinibar(consumoBase);
    }

    @Override
    public double calcularTotalMinibar(double consumoBase) {
        if (consumoBase <= 0) {
            return 0.0;
        }
        return consumoBase * (1.0 + IVA_MINIBAR);
    }
}