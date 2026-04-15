package rubrica.exception;

/**
 * Wrappa gli errori I/O del repository in un'eccezione di dominio (UNIT-014).
 *
 * Separa il layer tecnico (IOException) dal layer applicativo: il Service
 * non conosce la causa tecnica, riceve solo un segnale di fallimento
 * persistenza e lo converte in messaggio utente.
 */
public class PersistenceException extends RuntimeException {

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

    public PersistenceException(String message) {
        super(message);
    }
}
