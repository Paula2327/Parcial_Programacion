package excepciones;

public class FechasInvalidasException extends Exception {
    public FechasInvalidasException(String mensaje) {
        super(mensaje);
    }
}