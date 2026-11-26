package excepciones;

public class HabitacionOcupadaException extends Exception {
    public HabitacionOcupadaException(String mensaje) {
        super(mensaje);
    }
}