package rubrica.system;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rubrica.exception.ValidationException;
import rubrica.model.Persona;
import rubrica.repository.FilePersonaRepository;
import rubrica.service.PersonaService;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di sistema — flusso applicativo base (UNIT-016 + UNIT-004).
 *
 * Verifica il percorso end-to-end senza GUI:
 *   Persona → PersonaService → FilePersonaRepository → disco → rilettura
 *
 * Usa un file temporaneo (@TempDir) per evitare dipendenze dall'ambiente.
 * Questo test copre i casi TC-01, TC-04, TC-05 della specifica.
 *
 * Fase TDD: RED — PersonaService e FilePersonaRepository non esistono ancora.
 */
@DisplayName("Flusso di sistema — senza GUI")
class RubricaFlowIT {

    @TempDir
    Path tempDir;

    private PersonaService service;
    private File dataFile;

    @BeforeEach
    void setUp() {
        dataFile = tempDir.resolve("informazioni.txt").toFile();
        FilePersonaRepository repository = new FilePersonaRepository(dataFile.getAbsolutePath());
        service = new PersonaService(repository);
        service.caricaDaFile();
    }

    // =========================================================================
    // TC-01 — Aggiungi persona e verificala presente
    // =========================================================================

    @Test
    @DisplayName("TC-01: aggiungi persona → compare nella lista")
    void aggiungiPersona_comparenellaLista() {
        Persona mario = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);
        service.aggiungi(mario);

        List<Persona> persone = service.getAll();
        assertEquals(1, persone.size());
        assertEquals("Mario", persone.get(0).getNome());
    }

    // =========================================================================
    // TC-04 — Persistenza tra sessioni (simulata con due istanze di service)
    // =========================================================================

    @Test
    @DisplayName("TC-04: dati sopravvivono alla chiusura e riapertura del servizio")
    void persistenza_traSessioni_datiMantenuti() {
        service.aggiungi(new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56));
        service.aggiungi(new Persona("Bill", "Gates", "via Redmond 10", "06688989", 60));

        // Simula riavvio: nuova istanza dello stesso file
        FilePersonaRepository repository2 = new FilePersonaRepository(dataFile.getAbsolutePath());
        PersonaService service2 = new PersonaService(repository2);
        service2.caricaDaFile();

        List<Persona> persone = service2.getAll();
        assertEquals(2, persone.size());
    }

    // =========================================================================
    // TC-05 — Formato file corretto dopo salvataggio
    // =========================================================================

    @Test
    @DisplayName("TC-05: il file informazioni.txt ha il formato nome;cognome;indirizzo;telefono;eta")
    void salvataggio_formatoFileCorretto() throws Exception {
        service.aggiungi(new Persona("Babbo", "Natale", "via del Polo Nord", "00000111", 99));

        String contenuto = java.nio.file.Files.readString(dataFile.toPath());
        assertTrue(contenuto.contains("Babbo;Natale;via del Polo Nord;00000111;99"),
            "Il file deve contenere la riga nel formato atteso con separatore ';'");
    }

    // =========================================================================
    // TC-08 — Avvio senza file esistente
    // =========================================================================

    @Test
    @DisplayName("TC-08: avvio senza informazioni.txt non genera errori, lista vuota")
    void avvioSenzaFile_nessunErrore_listaVuota() {
        // Il file non esiste ancora in questa nuova directory temporanea
        File fileInesistente = tempDir.resolve("non_esiste.txt").toFile();
        FilePersonaRepository repo = new FilePersonaRepository(fileInesistente.getAbsolutePath());
        PersonaService nuovoService = new PersonaService(repo);

        assertDoesNotThrow(nuovoService::caricaDaFile);
        assertTrue(nuovoService.getAll().isEmpty());
    }

    // =========================================================================
    // Flusso modifica
    // =========================================================================

    @Test
    @DisplayName("aggiorna contatto esistente — i nuovi dati sostituiscono i vecchi")
    void aggiorna_contatto_nuoviDatiSostituisconoVecchi() {
        service.aggiungi(new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30));

        Persona aggiornato = new Persona("Luigi", "Verdi", "Via Napoli 5", "0698765", 25);
        service.aggiorna(0, aggiornato);

        Persona risultato = service.getAll().get(0);
        assertEquals("Luigi", risultato.getNome());
        assertEquals("Verdi",  risultato.getCognome());
    }

    // =========================================================================
    // Flusso eliminazione (TC-03)
    // =========================================================================

    @Test
    @DisplayName("TC-03: elimina elemento centrale — lista aggiornata correttamente")
    void elimina_elementoCentrale_listaCoerente() {
        service.aggiungi(new Persona("A", "Alfa",  "Via 1", "0611111", 20));
        service.aggiungi(new Persona("B", "Beta",  "Via 2", "0622222", 30));
        service.aggiungi(new Persona("C", "Gamma", "Via 3", "0633333", 40));

        service.elimina(1); // rimuove "B Beta"

        List<Persona> persone = service.getAll();
        assertEquals(2, persone.size());
        assertEquals("A", persone.get(0).getNome());
        assertEquals("C", persone.get(1).getNome());
    }

    // =========================================================================
    // TC-02 — Modifica: i dati aggiornati sono recuperabili (caso requisiti 2)
    // =========================================================================

    @Test
    @DisplayName("TC-02: aggiungi persona, modificala, i nuovi dati sono corretti in memoria")
    void modifica_personaEsistente_datiAggiornatiRecuperabili() {
        service.aggiungi(new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30));

        Persona modificata = new Persona("Mario", "Rossi", "Via Milano 9", "0699999", 31);
        service.aggiorna(0, modificata);

        Persona recuperata = service.getAll().get(0);
        assertEquals("Via Milano 9", recuperata.getIndirizzo(),
            "L'indirizzo deve riflettere la modifica");
        assertEquals(31, recuperata.getEta(),
            "L'età deve riflettere la modifica");
    }

    // =========================================================================
    // TC-02b — I dati modificati persistono su file e sono ricaricabili
    // =========================================================================

    @Test
    @DisplayName("TC-02b: i dati modificati sopravvivono alla riapertura del servizio")
    void modifica_personaEsistente_datiPersistono() {
        service.aggiungi(new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30));
        service.aggiorna(0, new Persona("Mario", "Rossi", "Via Nuova 5", "0611111", 35));

        // Simula riavvio
        FilePersonaRepository repo2 = new FilePersonaRepository(dataFile.getAbsolutePath());
        PersonaService service2 = new PersonaService(repo2);
        service2.caricaDaFile();

        assertEquals("Via Nuova 5", service2.getAll().get(0).getIndirizzo());
    }

    // =========================================================================
    // TC-03 completo — Aggiunta 3 persone, elimina centrale, modifica ultima,
    //                   verifica coerenza (caso requisiti 3)
    // =========================================================================

    @Test
    @DisplayName("TC-03c: aggiungi 3, elimina centrale, modifica ultima — lista e dati coerenti")
    void aggiunta3_eliminaCentrale_modificaUltima_tuttiIDatiCoerenti() {
        service.aggiungi(new Persona("Anna",  "Alfa",  "Via 1", "0611111", 20));
        service.aggiungi(new Persona("Bruno", "Beta",  "Via 2", "0622222", 30));
        service.aggiungi(new Persona("Carlo", "Gamma", "Via 3", "0633333", 40));

        // Elimina elemento centrale (Bruno Beta)
        service.elimina(1);

        // Modifica ultimo elemento (ora Carlo Gamma è all'indice 1)
        service.aggiorna(1, new Persona("Carlo", "Gamma", "Via Modificata", "0644444", 45));

        List<Persona> persone = service.getAll();
        assertEquals(2, persone.size(), "Devono restare 2 persone dopo l'eliminazione");

        // Verifica primo elemento invariato
        assertEquals("Anna",  persone.get(0).getNome());
        assertEquals("Alfa",  persone.get(0).getCognome());

        // Verifica ultimo elemento modificato
        assertEquals("Via Modificata", persone.get(1).getIndirizzo());
        assertEquals(45, persone.get(1).getEta());
    }

    // =========================================================================
    // TC-03d — Dati coerenti dopo operazioni miste anche dopo riapertura
    // =========================================================================

    @Test
    @DisplayName("TC-03d: dopo operazioni miste, i dati persistono coerenti sul file")
    void operazioniMiste_datiPersistonoCoerenti() {
        service.aggiungi(new Persona("Anna",  "Alfa",  "Via 1", "0611111", 20));
        service.aggiungi(new Persona("Bruno", "Beta",  "Via 2", "0622222", 30));
        service.aggiungi(new Persona("Carlo", "Gamma", "Via 3", "0633333", 40));
        service.elimina(1);
        service.aggiorna(1, new Persona("Carlo", "Gamma", "Via Modificata", "0644444", 45));

        // Simula riapertura
        FilePersonaRepository repo2 = new FilePersonaRepository(dataFile.getAbsolutePath());
        PersonaService service2 = new PersonaService(repo2);
        service2.caricaDaFile();

        List<Persona> persone = service2.getAll();
        assertEquals(2, persone.size());
        assertEquals("Anna",          persone.get(0).getNome());
        assertEquals("Via Modificata", persone.get(1).getIndirizzo());
    }

    // =========================================================================
    // TC-04b — Caso requisiti 4: aggiungi 1, riapri, aggiungi 2, riapri, verifica tutto
    // =========================================================================

    @Test
    @DisplayName("TC-04b: aggiungi 1 + chiudi, riapri + aggiungi 2 + chiudi, riapri — 3 presenti")
    void persistenza_sessioni_multiple_tuttiIContatti() {
        // Prima sessione: aggiungi 1
        service.aggiungi(new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56));

        // Seconda sessione
        FilePersonaRepository repo2 = new FilePersonaRepository(dataFile.getAbsolutePath());
        PersonaService service2 = new PersonaService(repo2);
        service2.caricaDaFile();
        assertEquals(1, service2.getAll().size(), "Dopo prima sessione deve esserci 1 contatto");
        service2.aggiungi(new Persona("Bill",  "Gates",  "via Redmond 10",    "06688989", 60));
        service2.aggiungi(new Persona("Babbo", "Natale", "via del Polo Nord", "00000111", 99));

        // Terza sessione
        FilePersonaRepository repo3 = new FilePersonaRepository(dataFile.getAbsolutePath());
        PersonaService service3 = new PersonaService(repo3);
        service3.caricaDaFile();

        List<Persona> persone = service3.getAll();
        assertEquals(3, persone.size(), "Devono esserci tutti e 3 i contatti");
        assertEquals("Jobs",   persone.get(0).getCognome());
        assertEquals("Gates",  persone.get(1).getCognome());
        assertEquals("Natale", persone.get(2).getCognome());
    }

    // =========================================================================
    // Validazione — il service blocca dati non validi prima di toccare il file
    // =========================================================================

    @Test
    @DisplayName("TV-01: salvataggio con nome vuoto lancia ValidationException, file non toccato")
    void aggiungi_nomeVuoto_fileNonToccato() {
        assertThrows(ValidationException.class,
            () -> service.aggiungi(new Persona("", "Rossi", "Via", "0612345", 30)));
        assertFalse(dataFile.exists(), "Il file non deve essere creato se la validazione fallisce");
    }
}
