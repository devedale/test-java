package rubrica;

import rubrica.config.RepositoryFactory;
import rubrica.repository.PersonaRepository;
import rubrica.service.PersonaService;
import rubrica.view.MainWindow;

import javax.swing.*;

/**
 * Punto di ingresso dell'applicazione (UNIT-025).
 *
 * Sequenza di avvio:
 *   1. RepositoryFactory legge app.properties e crea il repository appropriato
 *   2. PersonaService viene creato con injection del repository
 *   3. caricaDaFile() popola la lista in memoria (se il file non esiste, nessun errore)
 *   4. MainWindow viene lanciata sull'EDT tramite SwingUtilities.invokeLater
 *
 * L'uso di invokeLater garantisce che tutta la GUI venga creata e manipolata
 * sull'Event Dispatch Thread (requisito Swing per la thread safety).
 */
public class Main {

    public static void main(String[] args) {
        PersonaRepository repository = RepositoryFactory.createPersonaRepository();
        PersonaService service = new PersonaService(repository);
        service.caricaDaFile();

        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(service);
            window.setVisible(true);
        });
    }
}
