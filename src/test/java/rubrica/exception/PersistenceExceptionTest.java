package rubrica.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per PersistenceException (UNIT-014).
 *
 * Wrappa gli errori I/O del repository in un'eccezione di dominio,
 * separando il layer tecnico dal layer applicativo.
 * Il Service la intercetta e la converte in messaggio utente.
 *
 * Fase TDD: RED — la classe non esiste ancora.
 */
@DisplayName("PersistenceException — contratto")
class PersistenceExceptionTest {

    @Test
    @DisplayName("Wrappa una IOException come causa")
    void costruttore_wrapsIOException() {
        IOException causa = new IOException("disco pieno");
        PersistenceException ex = new PersistenceException("Errore scrittura file", causa);

        assertEquals("Errore scrittura file", ex.getMessage());
        assertSame(causa, ex.getCause());
    }

    @Test
    @DisplayName("È una RuntimeException")
    void eUnaRuntimeException() {
        assertInstanceOf(RuntimeException.class,
            new PersistenceException("test", new IOException()));
    }
}
