package rubrica.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per ValidationException (UNIT-012).
 *
 * Verifica che l'eccezione trasporti il messaggio localizzato
 * che la View mostrerà tramite JOptionPane.
 *
 * Fase TDD: RED — la classe non esiste ancora.
 */
@DisplayName("ValidationException — contratto")
class ValidationExceptionTest {

    @Test
    @DisplayName("Il messaggio è disponibile tramite getMessage()")
    void costruttore_messaggioDisponibileViaGetMessage() {
        ValidationException ex = new ValidationException("Il nome non può essere vuoto");
        assertEquals("Il nome non può essere vuoto", ex.getMessage());
    }

    @Test
    @DisplayName("È una RuntimeException (non richiede throws in firma)")
    void eUnaRuntimeException() {
        assertInstanceOf(RuntimeException.class, new ValidationException("test"));
    }
}
