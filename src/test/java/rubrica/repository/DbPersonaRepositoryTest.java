package rubrica.repository;

import org.junit.jupiter.api.*;
import rubrica.model.Persona;
import rubrica.service.PersonaService;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di sistema per DbPersonaRepository (UNIT-005 / EX-05).
 *
 * Usa H2 in modalità compatibilità MySQL (MODE=MySQL) per eseguire
 * i test senza un server MySQL reale. Lo schema viene ricreato prima
 * di ogni test (@BeforeEach) per garantire isolamento completo.
 *
 * Copre: add, update, delete, findAll, saveAll, loadAll e
 * l'integrazione con PersonaService (caricaDaFile → aggiungi → elimina).
 */
@DisplayName("DbPersonaRepository — JDBC con H2 in-memory")
class DbPersonaRepositoryTest {

    private static final String URL =
        "jdbc:h2:mem:rubrica;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
    private static final String USER = "sa";
    private static final String PASS = "";

    private DbPersonaRepository repo;

    @BeforeEach
    void setUp() throws Exception {
        // Ricrea la tabella ad ogni test per isolamento
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             Statement st = c.createStatement()) {
            st.execute("DROP TABLE IF EXISTS persona");
            st.execute("""
                CREATE TABLE persona (
                    id        INT AUTO_INCREMENT PRIMARY KEY,
                    nome      VARCHAR(100) NOT NULL,
                    cognome   VARCHAR(100) NOT NULL,
                    indirizzo VARCHAR(255) DEFAULT '',
                    telefono  VARCHAR(20)  NOT NULL,
                    eta       TINYINT      NOT NULL
                )
                """);
        }
        repo = new DbPersonaRepository(URL, USER, PASS);
    }

    // ─── add / findAll ────────────────────────────────────────────────────────

    @Test
    @DisplayName("add inserisce la persona e findAll la restituisce")
    void add_inseriscePersona_findAllLaRestituisce() {
        repo.add(new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30));

        List<Persona> lista = repo.findAll();
        assertEquals(1, lista.size());
        assertEquals("Mario", lista.get(0).getNome());
        assertEquals("Rossi", lista.get(0).getCognome());
        assertEquals(30,      lista.get(0).getEta());
    }

    @Test
    @DisplayName("findAll su tabella vuota restituisce lista vuota")
    void findAll_tabellaVuota_restituisceListaVuota() {
        assertTrue(repo.findAll().isEmpty());
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("update modifica la persona all'indice indicato")
    void update_modificaPersonaCorretta() {
        repo.add(new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30));
        repo.update(0, new Persona("Luigi", "Verdi", "Via Torino 2", "0698765", 25));

        List<Persona> lista = repo.findAll();
        assertEquals(1, lista.size());
        assertEquals("Luigi", lista.get(0).getNome());
        assertEquals("Verdi", lista.get(0).getCognome());
        assertEquals(25,      lista.get(0).getEta());
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("delete rimuove la persona all'indice indicato")
    void delete_rimuovePersonaCorretta() {
        repo.add(new Persona("Mario", "Rossi",  "Via Roma 1",   "0612345", 30));
        repo.add(new Persona("Luigi", "Verdi",  "Via Torino 2", "0698765", 25));
        repo.add(new Persona("Anna",  "Bianchi","Via Milano 3", "0611111", 40));

        repo.delete(1); // elimina il secondo (Luigi)

        List<Persona> lista = repo.findAll();
        assertEquals(2, lista.size());
        assertEquals("Mario", lista.get(0).getNome());
        assertEquals("Anna",  lista.get(1).getNome());
    }

    // ─── saveAll / loadAll ────────────────────────────────────────────────────

    @Test
    @DisplayName("saveAll sovrascrive tutto e loadAll rileva i nuovi dati")
    void saveAll_loadAll_coerenzaCompleta() {
        repo.add(new Persona("Vecchio", "Contatto", "", "0600000", 50));

        List<Persona> nuovi = List.of(
            new Persona("Steve", "Jobs",  "via Cupertino 13", "0612344", 56),
            new Persona("Bill",  "Gates", "via Redmond 10",   "06688989", 60)
        );
        repo.saveAll(nuovi);

        List<Persona> caricati = repo.loadAll();
        assertEquals(2, caricati.size());
        assertEquals("Steve", caricati.get(0).getNome());
        assertEquals("Bill",  caricati.get(1).getNome());
    }

    @Test
    @DisplayName("loadAll su tabella vuota restituisce lista vuota")
    void loadAll_tabellaVuota_restituisceListaVuota() {
        assertTrue(repo.loadAll().isEmpty());
    }

    // ─── Integrazione con PersonaService ─────────────────────────────────────

    @Test
    @DisplayName("PersonaService con DbRepository: aggiungi → getAll → elimina")
    void personaService_conDbRepository_flussoCrudCompleto() {
        PersonaService service = new PersonaService(repo);
        service.caricaDaFile(); // loadAll() → lista vuota

        service.aggiungi(new Persona("Mario", "Rossi",  "Via Roma 1",   "0612345", 30));
        service.aggiungi(new Persona("Luigi", "Verdi",  "Via Torino 2", "0698765", 25));
        service.aggiungi(new Persona("Anna",  "Bianchi","Via Milano 3", "0611111", 40));

        assertEquals(3, service.getAll().size());

        service.elimina(1); // elimina Luigi (indice 1)

        List<Persona> dopo = service.getAll();
        assertEquals(2, dopo.size());
        assertEquals("Mario", dopo.get(0).getNome());
        assertEquals("Anna",  dopo.get(1).getNome());
    }

    @Test
    @DisplayName("PersonaService con DbRepository: persistenza tra due istanze service")
    void personaService_conDbRepository_persistenzaTraIstanze() {
        PersonaService service1 = new PersonaService(repo);
        service1.caricaDaFile();
        service1.aggiungi(new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56));

        // Simula riavvio: nuova istanza service con stesso repo (stessa connessione H2)
        DbPersonaRepository repo2 = new DbPersonaRepository(URL, USER, PASS);
        PersonaService service2 = new PersonaService(repo2);
        service2.caricaDaFile();

        assertEquals(1, service2.getAll().size());
        assertEquals("Steve", service2.getAll().get(0).getNome());
    }
}
