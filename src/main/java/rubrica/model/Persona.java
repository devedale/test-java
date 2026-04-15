package rubrica.model;

/**
 * DTO che rappresenta un singolo contatto della rubrica (UNIT-001).
 *
 * Responsabilità limitate a: campi, costruttori, getter/setter, toString.
 * Nessuna logica applicativa, nessun accesso a risorse esterne.
 * Per il mapping DB↔model vedere FilePersonaRepository / DbPersonaRepository.
 */
public class Persona {

    private String nome;
    private String cognome;
    private String indirizzo;
    private String telefono;
    private int    eta;

    /** Costruttore vuoto richiesto da alcuni framework e da EditorPersonaWindow. */
    public Persona() { }

    /** Costruttore completo: usato da FilePersonaRepository.loadAll() e da EditorPersonaWindow. */
    public Persona(String nome, String cognome, String indirizzo, String telefono, int eta) {
        this.nome      = nome;
        this.cognome   = cognome;
        this.indirizzo = indirizzo;
        this.telefono  = telefono;
        this.eta       = eta;
    }

    // -------------------------------------------------------------------------
    // Getter / Setter
    // -------------------------------------------------------------------------

    public String getNome()      { return nome; }
    public void   setNome(String nome)           { this.nome = nome; }

    public String getCognome()   { return cognome; }
    public void   setCognome(String cognome)     { this.cognome = cognome; }

    public String getIndirizzo() { return indirizzo; }
    public void   setIndirizzo(String indirizzo) { this.indirizzo = indirizzo; }

    public String getTelefono()  { return telefono; }
    public void   setTelefono(String telefono)   { this.telefono = telefono; }

    public int    getEta()       { return eta; }
    public void   setEta(int eta)                { this.eta = eta; }

    // -------------------------------------------------------------------------
    // Rappresentazione testuale — usata nei messaggi di conferma eliminazione:
    // "Eliminare la persona COGNOME Nome?" (spec.md §7.3)
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return cognome + " " + nome;
    }
}
