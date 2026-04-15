package rubrica.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import rubrica.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di modulo per NameValidator (UNIT-008).
 *
 * Regole verificate (da shared-state.yaml):
 *   - non vuoto
 *   - lunghezza 1–100 caratteri
 *
 * Il validator è stateless: non conserva stato tra chiamate,
 * quindi può essere istanziato una volta sola per tutti i test.
 *
 * Fase TDD: RED — la classe non esiste ancora.
 */
@DisplayName("NameValidator — regole nome/cognome")
class NameValidatorTest {

    private NameValidator validator;

    @BeforeEach
    void setUp() {
        validator = new NameValidator();
    }

    @Test
    @DisplayName("Un nome valido non lancia eccezione")
    void validate_nomeValido_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate("Mario", "nome"));
    }

    @Test
    @DisplayName("Un nome di un solo carattere è accettato (boundary minimo)")
    void validate_nomeUnCarattere_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate("A", "nome"));
    }

    @Test
    @DisplayName("Stringa vuota lancia ValidationException")
    void validate_nomeVuoto_lanciaValidationException() {
        ValidationException ex = assertThrows(
            ValidationException.class,
            () -> validator.validate("", "nome")
        );
        // Il messaggio deve contenere il nome del campo per orientare l'utente
        assertTrue(ex.getMessage().toLowerCase().contains("nome"),
            "Il messaggio di errore dovrebbe citare il campo 'nome'");
    }

    @Test
    @DisplayName("Valore null lancia ValidationException")
    void validate_nomeNull_lanciaValidationException() {
        assertThrows(ValidationException.class,
            () -> validator.validate(null, "nome"));
    }

    @Test
    @DisplayName("Nome di 101 caratteri supera il limite massimo")
    void validate_nomeTroppoLungo_lanciaValidationException() {
        String troppoLungo = "A".repeat(101);
        assertThrows(ValidationException.class,
            () -> validator.validate(troppoLungo, "nome"));
    }

    @Test
    @DisplayName("Nome di 100 caratteri è accettato (boundary massimo)")
    void validate_nome100Caratteri_nonLanciaEccezione() {
        String esattamente100 = "A".repeat(100);
        assertDoesNotThrow(() -> validator.validate(esattamente100, "nome"));
    }

    @ParameterizedTest(name = "Campo ''{0}'' — stringa vuota lancia eccezione")
    @ValueSource(strings = {"nome", "cognome"})
    @DisplayName("Funziona per qualsiasi campo nome/cognome")
    void validate_campiNomeCognome_stringaVuotaLanciaEccezione(String fieldName) {
        assertThrows(ValidationException.class,
            () -> validator.validate("", fieldName));
    }
}
