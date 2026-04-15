package rubrica.logging;

/**
 * Classe base astratta della Chain of Responsibility per il logging (UNIT-018).
 *
 * Ogni handler concreto:
 *   1. esegue la propria logica di logging
 *   2. chiama next.handle(event) per proseguire la chain
 *
 * La chain è esclusivamente passiva: registra eventi, non interrompe il flusso
 * applicativo. Il PersonaService costruisce e attraversa la chain a ogni operazione.
 *
 * Pattern alternativo considerato: Decorator. Scartato perché la chain permette
 * di aggiungere/rimuovere handler a runtime senza toccare i collaboratori.
 */
public abstract class LoggingHandler {

    private LoggingHandler next;

    /**
     * Imposta il successore nella chain.
     * Restituisce il successore per permettere il concatenamento fluente:
     *   h1.setNext(h2).setNext(h3)
     */
    public LoggingHandler setNext(LoggingHandler next) {
        this.next = next;
        return next;
    }

    /**
     * Gestisce l'evento: ogni sottoclasse implementa la propria logica,
     * poi chiama propagate(event) per passare il controllo al successore.
     */
    public abstract void handle(LogEvent event);

    /**
     * Propaga l'evento al successore se presente.
     * Da chiamare al termine di ogni implementazione di handle().
     */
    protected void propagate(LogEvent event) {
        if (next != null) {
            next.handle(event);
        }
    }
}
