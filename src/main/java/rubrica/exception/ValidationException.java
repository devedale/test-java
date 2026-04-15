package rubrica.exception;

/**
 * Lanciata quando un campo non supera le regole di validazione (UNIT-012).
 * Contiene il messaggio localizzato che la View mostrerà via JOptionPane.
 *
 * Scelta: RuntimeException evita la propagazione obbligatoria nei metodi
 * del Service, mantenendo la firma pulita (nessun throws dichiarato).
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
