package rubrica.logging;

/**
 * DTO che trasporta le informazioni di un evento da loggare (UNIT-019).
 *
 * Immutabile per costruzione: il timestamp viene impostato automaticamente
 * all'istante di creazione tramite System.currentTimeMillis().
 * Gli handler della chain ricevono questo oggetto e lo leggono — non lo modificano.
 */
public class LogEvent {

    private final String operazione;
    private final String esito;
    private final String messaggio;
    private final long   timestamp;

    public LogEvent(String operazione, String esito, String messaggio) {
        this.operazione = operazione;
        this.esito      = esito;
        this.messaggio  = messaggio;
        this.timestamp  = System.currentTimeMillis();
    }

    /** Costruttore con timestamp esplicito — usato nei test per controllare il valore. */
    public LogEvent(String operazione, String esito, String messaggio, long timestamp) {
        this.operazione = operazione;
        this.esito      = esito;
        this.messaggio  = messaggio;
        this.timestamp  = timestamp;
    }

    public String getOperazione() { return operazione; }
    public String getEsito()      { return esito; }
    public String getMessaggio()  { return messaggio; }
    public long   getTimestamp()  { return timestamp; }
}
