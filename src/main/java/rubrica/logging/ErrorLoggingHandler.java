package rubrica.logging;

/**
 * Logga errori ed eccezioni su stderr (UNIT-023).
 * Separato da OutcomeLoggingHandler per distinguere esito positivo da negativo
 * senza condizionali nell'output — approccio mutuato da Unix streams (stdout/stderr).
 */
public class ErrorLoggingHandler extends LoggingHandler {

    @Override
    public void handle(LogEvent event) {
        System.err.printf("[ERROR] operazione: %s | %s%n",
            event.getOperazione(), event.getMessaggio());
        propagate(event);
    }
}
