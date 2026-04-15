package rubrica.logging;

/**
 * Logga l'esito della fase di validazione (UNIT-021).
 * Utile per tracciare i rifiuti di input non validi.
 */
public class ValidationLoggingHandler extends LoggingHandler {

    @Override
    public void handle(LogEvent event) {
        System.out.printf("[VALIDATION] operazione: %s | esito: %s | %s%n",
            event.getOperazione(), event.getEsito(), event.getMessaggio());
        propagate(event);
    }
}
