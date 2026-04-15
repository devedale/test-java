package rubrica.logging;

/**
 * Logga l'ingresso di ogni richiesta al Service (UNIT-020).
 * Primo handler della chain — documenta l'operazione avviata.
 */
public class RequestLoggingHandler extends LoggingHandler {

    @Override
    public void handle(LogEvent event) {
        System.out.printf("[REQUEST] %s | operazione: %s%n",
            event.getTimestamp(), event.getOperazione());
        propagate(event);
    }
}
