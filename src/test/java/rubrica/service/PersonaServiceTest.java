package rubrica.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rubrica.exception.ValidationException;
import rubrica.model.Persona;
import rubrica.repository.PersonaRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test di modulo per PersonaService (UNIT-016).
 *
 * Usa Mockito per isolare il repository: verifica che il Service
 * rispetti il proprio contratto (delega, validazione, blocco) senza
 * dipendere da file o DB.
 *
 * Pattern: il repository è un collaboratore — viene verificato il
 * comportamento del Service, non l'implementazione del repository.
 *
 * Fase TDD: RED — la classe PersonaService non esiste ancora.
 */
@DisplayName("PersonaService — orchestrazione e validazione")
@ExtendWith(MockitoExtension.class)
class PersonaServiceTest {

    @Mock
    private PersonaRepository repository;

    private PersonaService service;

    @BeforeEach
    void setUp() {
        // Il Service riceve il repository tramite costruttore (dependency injection manuale).
        // Questa scelta rende il Service testabile senza RepositoryFactory.
        service = new PersonaService(repository);
    }

    // =========================================================================
    // Flusso base: aggiunta contatto valido
    // =========================================================================

    @Test
    @DisplayName("aggiungi con persona valida delega al repository")
    void aggiungi_personaValida_delegaAlRepository() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);
        service.aggiungi(p);
        verify(repository, times(1)).add(p);
    }

    @Test
    @DisplayName("aggiungi con persona valida provoca il salvataggio su file")
    void aggiungi_personaValida_salvaTutteLePersone() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);
        when(repository.findAll()).thenReturn(List.of(p));

        service.aggiungi(p);

        verify(repository, times(1)).saveAll(any());
    }

    // =========================================================================
    // Validazione — la ValidationException deve bloccare l'accesso al repository
    // =========================================================================

    @Test
    @DisplayName("aggiungi con nome vuoto lancia ValidationException senza toccare il repository")
    void aggiungi_nomeVuoto_lanciaValidationExceptionSenzaToccarRepository() {
        Persona p = new Persona("", "Rossi", "Via Roma 1", "0612345", 30);

        assertThrows(ValidationException.class, () -> service.aggiungi(p));
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("aggiungi con telefono non valido lancia ValidationException senza toccare il repository")
    void aggiungi_telefonoNonValido_lanciaValidationExceptionSenzaToccarRepository() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "ABCDEF", 30);

        assertThrows(ValidationException.class, () -> service.aggiungi(p));
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("aggiungi con età fuori range lancia ValidationException senza toccare il repository")
    void aggiungi_etaFuoriRange_lanciaValidationExceptionSenzaToccarRepository() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 150);

        assertThrows(ValidationException.class, () -> service.aggiungi(p));
        verifyNoInteractions(repository);
    }

    // =========================================================================
    // Modifica e eliminazione
    // =========================================================================

    @Test
    @DisplayName("aggiorna con persona valida delega al repository")
    void aggiorna_personaValida_delegaAlRepository() {
        Persona p = new Persona("Luigi", "Bianchi", "Via Napoli 5", "0698765", 25);
        service.aggiorna(0, p);
        verify(repository, times(1)).update(0, p);
    }

    @Test
    @DisplayName("elimina con indice valido delega al repository")
    void elimina_indiceValido_delegaAlRepository() {
        service.elimina(0);
        verify(repository, times(1)).delete(0);
    }

    // =========================================================================
    // Lettura
    // =========================================================================

    @Test
    @DisplayName("getAll restituisce la lista dal repository")
    void getAll_restituisceListaDalRepository() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);
        when(repository.findAll()).thenReturn(List.of(p));

        List<Persona> result = service.getAll();

        assertEquals(1, result.size());
        assertEquals("Mario", result.get(0).getNome());
    }

    @Test
    @DisplayName("caricaDaFile delega loadAll al repository e popola la lista")
    void caricaDaFile_propagaIlRisultatoDalRepository() {
        Persona p = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
        when(repository.loadAll()).thenReturn(List.of(p));

        service.caricaDaFile();

        assertEquals(1, service.getAll().size());
    }
}
