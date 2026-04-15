package rubrica.repository;

import rubrica.exception.PersistenceException;
import rubrica.model.Persona;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Implementazione JDBC di PersonaRepository su MySQL (UNIT-005 / EX-05).
 *
 * Priorità credenziali (dalla più alta alla più bassa):
 *   1. Variabili d'ambiente DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD
 *      (iniettate da docker-compose.db.yml)
 *   2. File credenziali_database.properties nella directory di esecuzione
 *   3. Default localhost/rubrica per sviluppo locale
 *
 * Ogni operazione di scrittura (add, update, delete) è immediata su DB —
 * saveAll() e loadAll() sono mantenuti per rispettare il contratto
 * PersonaRepository (usati da PersonaService).
 */
public class DbPersonaRepository implements PersonaRepository {

    private final String url;
    private final String user;
    private final String password;

    public DbPersonaRepository() {
        Properties creds = loadCredentials();
        String host = creds.getProperty("db.host", "localhost");
        String port = creds.getProperty("db.port", "3306");
        String name = creds.getProperty("db.name", "rubrica");
        this.user     = creds.getProperty("db.user", "rubrica_user");
        this.password = creds.getProperty("db.password", "rubrica_pass");
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + name
                 + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    /**
     * Costruttore per i test: accetta URL, user e password diretti.
     * Usato da DbPersonaRepositoryTest con H2 in-memory.
     */
    DbPersonaRepository(String url, String user, String password) {
        this.url      = url;
        this.user     = user;
        this.password = password;
    }

    // ─── PersonaRepository ────────────────────────────────────────────────────

    @Override
    public void add(Persona p) {
        String sql = "INSERT INTO persona (nome, cognome, indirizzo, telefono, eta) VALUES (?,?,?,?,?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, p);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Errore salvataggio contatto: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(int index, Persona p) {
        int id = findIdByIndex(index);
        String sql = "UPDATE persona SET nome=?, cognome=?, indirizzo=?, telefono=?, eta=? WHERE id=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, p);
            ps.setInt(6, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Errore modifica contatto: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int index) {
        int id = findIdByIndex(index);
        String sql = "DELETE FROM persona WHERE id=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Errore eliminazione contatto: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Persona> findAll() {
        return queryAll();
    }

    @Override
    public void saveAll(List<Persona> persone) {
        // In modalità DB ogni operazione è già persistita individualmente;
        // saveAll() è necessario per rispettare il contratto (chiamato da PersonaService).
        // Implementazione: sostituisce tutto il contenuto della tabella.
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM persona");
            String sql = "INSERT INTO persona (nome, cognome, indirizzo, telefono, eta) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (Persona p : persone) {
                    setParams(ps, p);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        } catch (SQLException e) {
            throw new PersistenceException("Errore saveAll: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Persona> loadAll() {
        return queryAll();
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private List<Persona> queryAll() {
        List<Persona> lista = new ArrayList<>();
        String sql = "SELECT nome, cognome, indirizzo, telefono, eta FROM persona ORDER BY id";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Persona p = new Persona();
                p.setNome(rs.getString("nome"));
                p.setCognome(rs.getString("cognome"));
                p.setIndirizzo(rs.getString("indirizzo"));
                p.setTelefono(rs.getString("telefono"));
                p.setEta(rs.getInt("eta"));
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Errore lettura contatti: " + e.getMessage(), e);
        }
        return lista;
    }

    /** Restituisce l'id DB della riga in posizione index (0-based, ordinata per id). */
    private int findIdByIndex(int index) {
        String sql = "SELECT id FROM persona ORDER BY id LIMIT 1 OFFSET ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, index);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
                throw new PersistenceException("Indice " + index + " non trovato nella tabella persona.");
            }
        } catch (SQLException e) {
            throw new PersistenceException("Errore ricerca id: " + e.getMessage(), e);
        }
    }

    private void setParams(PreparedStatement ps, Persona p) throws SQLException {
        ps.setString(1, p.getNome());
        ps.setString(2, p.getCognome());
        ps.setString(3, p.getIndirizzo() != null ? p.getIndirizzo() : "");
        ps.setString(4, p.getTelefono());
        ps.setInt(5, p.getEta());
    }

    // ─── Caricamento credenziali ──────────────────────────────────────────────

    private static Properties loadCredentials() {
        Properties props = new Properties();

        // 1. Variabili d'ambiente (Docker / docker-compose.db.yml)
        String host = System.getenv("DB_HOST");
        String port = System.getenv("DB_PORT");
        String name = System.getenv("DB_NAME");
        String usr  = System.getenv("DB_USER");
        String pwd  = System.getenv("DB_PASSWORD");

        if (host != null) props.setProperty("db.host", host);
        if (port != null) props.setProperty("db.port", port);
        if (name != null) props.setProperty("db.name", name);
        if (usr  != null) props.setProperty("db.user", usr);
        if (pwd  != null) props.setProperty("db.password", pwd);

        // 2. File credenziali_database.properties (uso locale senza Docker)
        //    Riempie solo i campi non già valorizzati dalle env var.
        java.nio.file.Path credsFile = Paths.get("credenziali_database.properties");
        if (Files.exists(credsFile)) {
            Properties file = new Properties();
            try (InputStream is = Files.newInputStream(credsFile)) {
                file.load(is);
                for (String key : new String[]{"db.host","db.port","db.name","db.user","db.password"}) {
                    if (!props.containsKey(key) && file.containsKey(key)) {
                        props.setProperty(key, file.getProperty(key));
                    }
                }
            } catch (IOException ignored) { }
        }

        return props;
    }
}
