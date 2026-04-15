package rubrica.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per ContactNotFoundException (UNIT-013).
 *
 * Lanciata dal Repository quando un indice non corrisponde ad alcun contatto.
 * Il Service la può catturare e convertire in messaggio utente.
 *
 * Fase TDD: RED — la classe non esiste ancora.
 */
@DisplayName("ContactNotFoundException — contratto")
class ContactNotFoundExceptionTest {

    @Test
    @DisplayName("Il messaggio è disponibile tramite getMessage()")
    void costruttore_messaggioDisponibileViaGetMessage() {
        ContactNotFoundException ex = new ContactNotFoundException("Contatto non trovato all'indice 5");
        assertEquals("Contatto non trovato all'indice 5", ex.getMessage());
    }

    @Test
    @DisplayName("È una RuntimeException")
    void eUnaRuntimeException() {
        assertInstanceOf(RuntimeException.class, new ContactNotFoundException("test"));
    }
}
