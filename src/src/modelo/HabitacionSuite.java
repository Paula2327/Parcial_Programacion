package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class HabitacionSuite extends Habitacion implements ConMinibar {
    private static final double TARIFA_NOCHE = 350_000.0;
    private static final double DESCUENTO_5_NOCHES_O_MAS = 0.10;
    private static final double IVA_MINIBAR = 0.19;

    public HabitacionSuite(String numero, int piso) {
        super(numero, piso, 4);
    }

    @Override
    public String getTipo() {
        return "SUITE";
    }

    @Override
    public double calcularAlojamiento(LocalDate entrada, LocalDate salida, int numPersonas) {
        long noches = ChronoUnit.DAYS.between(entrada, salida);
        double subtotal = 0.0;
        for (int i = 0; i < noches; i++) {
            LocalDate noche = entrada.plusDays(i);
            subtotal += aplicarTemporadaAltaSiCorresponde(noche, TARIFA_NOCHE);
        }
        if (noches >= 5) {
            subtotal *= (1.0 - DESCUENTO_5_NOCHES_O_MAS);
        }
        return subtotal;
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