package rubrica.repository;

import rubrica.exception.PersistenceException;
import rubrica.model.Persona;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Implementazione file-based del repository (UNIT-012).
 *
 * Formato del file: una riga per contatto, campi separati da ";":
 *   nome;cognome;indirizzo;telefono;eta
 *
 * Il percorso del file è parametrico per abilitare @TempDir in RubricaFlowIT.
 * Le righe malformate vengono saltate silenziosamente — robustezza contro
 * file corrotti o parzialmente scritti.
 *
 * saveAll() riscrive l'intero file a ogni modifica (approccio justificato
 * dalla dimensione tipica di una rubrica personale; cfr. spec §4.1).
 */
public class FilePersonaRepository implements PersonaRepository {

    private final String filePath;
    private final List<Persona> persone;

    public FilePersonaRepository(String filePath) {
        this.filePath = filePath;
        this.persone = new ArrayList<>();
    }

    @Override
    public void add(Persona p) {
        persone.add(p);
    }

    @Override
    public void update(int index, Persona p) {
        persone.set(index, p);
    }

    @Override
    public void delete(int index) {
        persone.remove(index);
    }

    @Override
    public List<Persona> findAll() {
        return new ArrayList<>(persone);
    }

    @Override
    public void saveAll(List<Persona> nuovePersone) {
        try (PrintStream ps = new PrintStream(new File(filePath))) {
            for (Persona p : nuovePersone) {
                ps.printf("%s;%s;%s;%s;%d%n",
                    p.getNome(), p.getCognome(), p.getIndirizzo(),
                    p.getTelefono(), p.getEta());
            }
            // Sincronizza la lista in memoria con quanto scritto su disco
            persone.clear();
            persone.addAll(nuovePersone);
        } catch (FileNotFoundException e) {
            throw new PersistenceException("Impossibile scrivere il file: " + filePath, e);
        }
    }

    @Override
    public List<Persona> loadAll() {
        File file = new File(filePath);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        List<Persona> caricati = new ArrayList<>();
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String riga = scanner.nextLine().trim();
                if (riga.isEmpty()) continue;
                String[] parti = riga.split(";", -1);
                if (parti.length != 5) continue; // riga malformata — skip silenzioso
                try {
                    String nome      = parti[0];
                    String cognome   = parti[1];
                    String indirizzo = parti[2];
                    String telefono  = parti[3];
                    int eta          = Integer.parseInt(parti[4].trim());
                    caricati.add(new Persona(nome, cognome, indirizzo, telefono, eta));
                } catch (NumberFormatException nfe) {
                    // Riga con campo età non numerico — skip silenzioso
                }
            }
        } catch (FileNotFoundException e) {
            // Race condition tra exists() e Scanner: trattata come file assente
            return new ArrayList<>();
        }
        persone.clear();
        persone.addAll(caricati);
        return new ArrayList<>(persone);
    }
}
