package rubrica.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rubrica.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di modulo per AgeValidator (UNIT-010).
 *
 * Regole verificate (da shared-state.yaml):
 *   - range 0–120 inclusi
 *
 * I boundary values (0 e 120) sono casi critici: un errore off-by-one
 * causerebbe il rifiuto di età valide. Il test li copre esplicitamente.
 *
 * Fase TDD: RED — la classe non esiste ancora.
 */
@DisplayName("AgeValidator — regole età")
class AgeValidatorTest {

    private AgeValidator validator;

    @BeforeEach
    void setUp() {
        validator = new AgeValidator();
    }

    @Test
    @DisplayName("Età 0 è accettata (boundary minimo)")
    void validate_etaZero_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate(0));
    }

    @Test
    @DisplayName("Età 120 è accettata (boundary massimo)")
    void validate_eta120_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate(120));
    }

    @Test
    @DisplayName("Età 60 è accettata (valore tipico)")
    void validate_etaTipica_nonLanciaEccezione() {
        assertDoesNotThrow(() -> validator.validate(60));
    }

    @Test
    @DisplayName("Età -1 lancia ValidationException")
    void validate_etaNegativa_lanciaValidationException() {
        assertThrows(ValidationException.class, () -> validator.validate(-1));
    }

    @Test
    @DisplayName("Età 121 supera il limite massimo")
    void validate_eta121_lanciaValidationException() {
        assertThrows(ValidationException.class, () -> validator.validate(121));
    }

    @Test
    @DisplayName("Età Integer.MAX_VALUE lancia ValidationException")
    void validate_etaMassimoPossibile_lanciaValidationException() {
        assertThrows(ValidationException.class, () -> validator.validate(Integer.MAX_VALUE));
    }
}
