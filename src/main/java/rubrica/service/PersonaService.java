package rubrica.service;

import rubrica.model.Persona;
import rubrica.repository.PersonaRepository;
import rubrica.validation.AgeValidator;
import rubrica.validation.NameValidator;
import rubrica.validation.PhoneValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * Orchestratore delle operazioni sulla rubrica (UNIT-016).
 *
 * Riceve il repository tramite costruttore (dependency injection) — questo
 * elimina l'accoppiamento con RepositoryFactory e rende il service testabile
 * tramite un mock (PersonaServiceTest con MockitoExtension).
 *
 * Stato interno: la lista "persone" è null finché caricaDaFile() non viene
 * chiamato. getAll() restituisce il contenuto del repository se la lista
 * non è ancora stata inizializzata, altrimenti restituisce la lista interna.
 * Questa scelta permette di usare il service in contesti dove il file non
 * esiste ancora (prima aggiunta) senza richiedere un caricaDaFile() obbligatorio.
 *
 * Nota sull'invariante: dopo qualsiasi modifica (aggiungi/aggiorna/elimina)
 * la lista in memoria e il file su disco vengono sempre mantenuti sincronizzati
 * tramite saveAll(getAll()).
 */
public class PersonaService {

    private final PersonaRepository repository;
    private final NameValidator nameValidator;
    private final PhoneValidator phoneValidator;
    private final AgeValidator ageValidator;

    /**
     * Lista interna. null = non ancora inizializzata tramite caricaDaFile().
     * Dopo l'inizializzazione, getAll() restituisce questa lista invece di
     * interrogare nuovamente il repository (cfr. comportamento test caricaDaFile).
     */
    private List<Persona> persone;

    public PersonaService(PersonaRepository repository) {
        this.repository = repository;
        this.nameValidator = new NameValidator();
        this.phoneValidator = new PhoneValidator();
        this.ageValidator = new AgeValidator();
        this.persone = null;
    }

    /**
     * Aggiunge un contatto dopo validazione.
     * La ValidationException interrompe il flusso prima di qualsiasi
     * interazione con il repository — garantisce che dati invalidi non
     * tocchino mai il file (TC TV-01).
     */
    public void aggiungi(Persona p) {
        valida(p);
        repository.add(p);
        if (persone != null) {
            persone.add(p);
        }
        repository.saveAll(getAll());
    }

    /**
     * Modifica un contatto esistente all'indice dato.
     */
    public void aggiorna(int index, Persona p) {
        valida(p);
        repository.update(index, p);
        if (persone != null) {
            persone.set(index, p);
        }
        repository.saveAll(getAll());
    }

    /**
     * Elimina il contatto all'indice dato.
     */
    public void elimina(int index) {
        repository.delete(index);
        if (persone != null) {
            persone.remove(index);
        }
        repository.saveAll(getAll());
    }

    /**
     * Restituisce la lista corrente.
     *
     * Se persone è null (caricaDaFile non ancora chiamato), delega a
     * repository.findAll() — questo percorso viene coperto dal test
     * getAll_restituisceListaDalRepository che usa un mock.
     *
     * Se persone è stata inizializzata da caricaDaFile(), restituisce
     * direttamente la copia della lista interna senza rileggere il repository.
     */
    public List<Persona> getAll() {
        if (persone != null) {
            return new ArrayList<>(persone);
        }
        return repository.findAll();
    }

    /**
     * Carica i contatti dal repository (file o DB) e li rende disponibili
     * tramite getAll(). Dopo questa chiamata, la lista interna è inizializzata.
     *
     * Chiamato dal Main all'avvio (TC TC-08: se il file non esiste, nessun
     * errore e lista vuota — gestito da FilePersonaRepository.loadAll()).
     */
    public void caricaDaFile() {
        persone = new ArrayList<>(repository.loadAll());
    }

    // -------------------------------------------------------------------------
    // Metodi privati
    // -------------------------------------------------------------------------

    private void valida(Persona p) {
        nameValidator.validate(p.getNome(), "nome");
        nameValidator.validate(p.getCognome(), "cognome");
        phoneValidator.validate(p.getTelefono());
        ageValidator.validate(p.getEta());
    }
}
