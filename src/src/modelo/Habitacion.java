package modelo;

import java.time.LocalDate;

public abstract class Habitacion {
    protected String numero;
    protected int piso;
    protected int capacidad;

    public Habitacion(String numero, int piso, int capacidad) {
        validarNumeroYPiso(numero, piso);
        this.numero = numero;
        this.piso = piso;
        this.capacidad = capacidad;
    }

    private void validarNumeroYPiso(String numero, int piso) {
        if (numero == null || !numero.matches("\\d{3}")) {
            throw new IllegalArgumentException("El número de habitación debe tener exactamente 3 dígitos.");
        }
        if (piso < 1 || piso > 9) {
            throw new IllegalArgumentException("El piso debe estar entre 1 y 9.");
        }
        int primerDigito = Character.getNumericValue(numero.charAt(0));
        if (primerDigito != piso) {
            throw new IllegalArgumentException(
                "El primer dígito de la habitación (" + primerDigito + ") debe coincidir con el piso (" + piso + ")."
            );
        }
    }

    protected boolean esTemporadaAlta(LocalDate noche) {
        int mes = noche.getMonthValue();
        int dia = noche.getDayOfMonth();
        return (mes == 12 && dia >= 15) || (mes == 1 && dia <= 15);
    }

    protected double aplicarTemporadaAltaSiCorresponde(LocalDate noche, double tarifaNoche) {
        return esTemporadaAlta(noche) ? tarifaNoche * 1.25 : tarifaNoche;
    }

    public abstract String getTipo();

    public abstract double calcularAlojamiento(LocalDate entrada, LocalDate salida, int numPersonas);

    public boolean admiteMinibar() {
        return false;
    }

    public double aplicarMinibar(double consumoBase) {
        return 0.0;
    }

    public String getNumero() {
        return numero;
    }

    public int getPiso() {
        return piso;
    }

    public int getCapacidad() {
        return capacidad;
    }

    @Override
    public String toString() {
        return numero + " - " + getTipo() + " (Piso " + piso + ", Cap: " + capacidad + ")";
    }
}