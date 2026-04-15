package rubrica.logging;

/**
 * Logga il completamento con successo di un'operazione (UNIT-022).
 */
public class OutcomeLoggingHandler extends LoggingHandler {

    @Override
    public void handle(LogEvent event) {
        System.out.printf("[OUTCOME] operazione: %s | esito: %s%n",
            event.getOperazione(), event.getEsito());
        propagate(event);
    }
}
