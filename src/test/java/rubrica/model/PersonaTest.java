package rubrica.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per Persona (UNIT-001).
 *
 * Verifica il contratto del DTO: costruzione, accesso ai campi, toString.
 * Nessuna logica applicativa deve risiedere in Persona — i test la rispecchiano.
 *
 * Fase TDD: RED — la classe Persona non esiste ancora.
 */
@DisplayName("Persona — contratto DTO")
class PersonaTest {

    @Test
    @DisplayName("Il costruttore completo valorizza tutti i campi")
    void costruttoreCompleto_valorizzaTuttiICampi() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);

        assertAll(
            () -> assertEquals("Mario",     p.getNome()),
            () -> assertEquals("Rossi",     p.getCognome()),
            () -> assertEquals("Via Roma 1",p.getIndirizzo()),
            () -> assertEquals("0612345",   p.getTelefono()),
            () -> assertEquals(30,          p.getEta())
        );
    }

    @Test
    @DisplayName("toString restituisce il formato 'COGNOME Nome'")
    void toString_restituisceFormatoCognomeNome() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);
        assertEquals("Rossi Mario", p.toString());
    }

    @Test
    @DisplayName("setNome aggiorna correttamente il campo nome")
    void setNome_aggiornaIlCampo() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);
        p.setNome("Luigi");
        assertEquals("Luigi", p.getNome());
    }

    @Test
    @DisplayName("setCognome aggiorna correttamente il campo cognome")
    void setCognome_aggiornaIlCampo() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);
        p.setCognome("Bianchi");
        assertEquals("Bianchi", p.getCognome());
    }

    @Test
    @DisplayName("setEta aggiorna correttamente il campo eta")
    void setEta_aggiornaIlCampo() {
        Persona p = new Persona("Mario", "Rossi", "Via Roma 1", "0612345", 30);
        p.setEta(45);
        assertEquals(45, p.getEta());
    }

    @Test
    @DisplayName("Il costruttore vuoto produce un oggetto con campi al valore di default")
    void costruttoreVuoto_campiDefault() {
        Persona p = new Persona();
        // I campi String devono essere null o stringa vuota — non devono lanciare NPE su accesso
        assertDoesNotThrow(p::getNome);
        assertDoesNotThrow(p::getCognome);
        assertDoesNotThrow(p::getTelefono);
    }
}
