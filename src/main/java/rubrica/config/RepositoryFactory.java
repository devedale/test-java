package rubrica.config;

import rubrica.repository.DbPersonaRepository;
import rubrica.repository.FilePersonaRepository;
import rubrica.repository.PersonaRepository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Factory per la creazione del PersonaRepository (UNIT-017).
 *
 * Priorità di lettura (dalla più alta alla più bassa):
 *   1. Variabile d'ambiente PERSISTENCE_TYPE  (iniettata da Docker / run.sh)
 *   2. Chiave persistence.type in app.properties (classpath)
 *   3. Default "file"
 *
 * Questo consente di cambiare modalità senza ricompilare il JAR: basta
 * impostare PERSISTENCE_TYPE=db nel container (docker-compose.db.yml).
 */
public class RepositoryFactory {

    private static final String ENV_PERSISTENCE_TYPE  = "PERSISTENCE_TYPE";
    private static final String PROPERTIES_FILE       = "app.properties";
    private static final String KEY_PERSISTENCE_TYPE  = "persistence.type";
    private static final String KEY_DATA_FILE_PATH    = "data.file.path";
    private static final String DEFAULT_FILE_PATH     = "informazioni.txt";

    private RepositoryFactory() {
        // Classe di utilità — nessuna istanza
    }

    public static PersonaRepository createPersonaRepository() {
        // 1. Variabile d'ambiente (Docker / run.sh --db la imposta a "db")
        String tipo = System.getenv(ENV_PERSISTENCE_TYPE);

        // 2. app.properties
        if (tipo == null || tipo.isBlank()) {
            Properties props = loadProperties();
            tipo = props.getProperty(KEY_PERSISTENCE_TYPE, "file");
        }

        tipo = tipo.trim().toLowerCase();

        switch (tipo) {
            case "db":
                return new DbPersonaRepository();
            case "file":
            default:
                Properties props = loadProperties();
                String filePath = props.getProperty(KEY_DATA_FILE_PATH, DEFAULT_FILE_PATH);
                return new FilePersonaRepository(filePath);
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = RepositoryFactory.class
                .getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            // In assenza di app.properties si usano i valori di default
        }
        return props;
    }
}
